package com.mrthaw.inventory_backend.purchase.goods_received.service;

import com.mrthaw.inventory_backend.form.form_approval.approval.api.FormApprovalBasedRequestDto;
import com.mrthaw.inventory_backend.common.util.constant.FormStatus;
import com.mrthaw.inventory_backend.common.util.constant.FormType;
import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.common.exception.InvalidFormStatusException;
import com.mrthaw.inventory_backend.common.exception.ItemMismatchException;
import com.mrthaw.inventory_backend.common.exception.ItemQtyExceedException;
import com.mrthaw.inventory_backend.common.util.CommonUtils;
import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.form.form_approval.approval.enum_constant.ApprovalStatus;
import com.mrthaw.inventory_backend.form.form_approval.approval.event.ApprovalReviewCompletionEvent;
import com.mrthaw.inventory_backend.form.form_approval.approval.event.SubmitForApprovalEvent;
import com.mrthaw.inventory_backend.form.form_approval.approval_setting.api.ApprovalSettingApi;
import com.mrthaw.inventory_backend.form.form_no_sequence.api.FormNoSequenceApi;
import com.mrthaw.inventory_backend.purchase.goods_received.dto.*;
import com.mrthaw.inventory_backend.purchase.goods_received.entity.GoodsReceived;


import com.mrthaw.inventory_backend.purchase.goods_received.entity.GoodsReceivedItem;
import com.mrthaw.inventory_backend.purchase.goods_received.jpa_specification.GoodsReceivedSpecification;
import com.mrthaw.inventory_backend.purchase.goods_received.mapper.GoodsReceivedMapper;
import com.mrthaw.inventory_backend.purchase.goods_received.repo.GoodsReceivedRepo;
import com.mrthaw.inventory_backend.inventory.stock_balance.enum_constant.StockTransactionType;
import com.mrthaw.inventory_backend.inventory.stock_balance.event.StockEventItem;
import com.mrthaw.inventory_backend.inventory.stock_balance.event.StockTransactionEvent;
import com.mrthaw.inventory_backend.master_data.business_location.entity.BusinessLocation;

import com.mrthaw.inventory_backend.purchase.purchase_order.api.PurchaseOrderApi;
import com.mrthaw.inventory_backend.purchase.purchase_order.dto.PurchaseOrderDetailResponseDto;

import com.mrthaw.inventory_backend.purchase.purchase_order.dto.PurchaseOrderItemRequestDto;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class GoodsReceivedServiceImpl implements GoodsReceivedService {

    private final GoodsReceivedRepo goodsReceivedRepo;

    private final FormNoSequenceApi formNoSequenceApi;

    private final PurchaseOrderApi purchaseOrderApi;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final ApprovalSettingApi approvalSettingApi;


    @Override
    public GoodsReceivedDetailResponseDto findById(Long goodsReceivedId) {
        return goodsReceivedRepo.findById(goodsReceivedId)
                .map(GoodsReceivedMapper::toDetailDto)
                .orElseThrow(() -> new DataNotFoundException("Goods Received not found"));
    }

    @Override
    public PageResult<GoodsReceivedResponseDto> searchGoodsReceiveds(GoodsReceivedSearchRequestDto searchRequestDto) {
        return PageResult.toPageResult(goodsReceivedRepo.findAll(GoodsReceivedSpecification.createSearchSpecification(searchRequestDto),
                        PageResult.createPageable(searchRequestDto, Sort.by("id").descending())),
                        GoodsReceivedMapper::toDto);
    }

    @Override
    public Long createGoodsReceived(GoodsReceivedCreateRequestDto createRequestDto) {

        GoodsReceived goodsReceived = GoodsReceived.builder()
                .goodsReceivedDate(createRequestDto.getGoodsReceivedDate())
                .businessLocation(new BusinessLocation(createRequestDto.getBusinessLocationId()))
                .remark(createRequestDto.getRemark())
                .build();

        if(CommonUtils.isValidString(createRequestDto.getPurchaseOrderNo()))
        {
            PurchaseOrderDetailResponseDto purchaseOrderResponseDto = purchaseOrderApi.findByPONo(createRequestDto.getPurchaseOrderNo());

            if (! purchaseOrderResponseDto.isValidToProcess())
                throw new InvalidFormStatusException("Current form status is" + FormStatus.getDescByCode(purchaseOrderResponseDto.getFormStatus().getCode()));

            goodsReceived.setReferenceFormNo(purchaseOrderResponseDto.getPurchaseOrderNo());

            if(! onlyContainPurchaseOrderItemList(createRequestDto.getItemList(), purchaseOrderResponseDto.getItemList()))
                throw new ItemMismatchException("Goods received item list doesn't match with purchase order item list");

            if(itemQtyExceedThanPurchaseOrderItemQty(createRequestDto.getItemList(), purchaseOrderResponseDto.getItemList()))
                throw new ItemQtyExceedException("Goods received item qty exceed than the purchase order item qty");

        }

        goodsReceivedRepo.save(goodsReceived);

        goodsReceived.addAllItems(
                createRequestDto.getItemList()
                        .stream()
                        .map(GoodsReceivedMapper::toGoodsReceivedItem)
                        .toList()
        );

        if(createRequestDto.isFormSubmit()) {
            goodsReceived.setGoodsReceivedNo(formNoSequenceApi.generateNextFormNo(FormType.GOODS_RECEIVED.getCode()));
            goodsReceived.setFormStatus(evaluateFormStatus());
        }
        else {
            goodsReceived.setFormStatus(FormStatus.DRAFT.getCode());
        }

        if(approvalSettingApi.isApprovalRequired(FormType.GOODS_RECEIVED.getCode())) {
            sendPendingApprovalEvent(createRequestDto, goodsReceived);
        }


        if(goodsReceived.getFormStatus().equals(FormStatus.COMPLETE.getCode())) { // direct submit
            onGoodsReceivedFormCompletion(goodsReceived);
        }
        else {
            if(CommonUtils.isValidString(createRequestDto.getPurchaseOrderNo())) // for every grn submit
                purchaseOrderApi.updatePurchaseOrderFormStatus(createRequestDto.getPurchaseOrderNo());
        }

        //This should only be called when the form is complete
//        if(CommonUtils.isValidString(createRequestDto.getPurchaseOrderNo())) {
//            purchaseOrderApi.updatePurchaseOrderOnGRNSubmit(goodsReceived.getReferenceFormNo(),
//                    convertToReceivableQtyMap(goodsReceived),
//                    goodsReceived.getFormStatus());
//        }

        return goodsReceived.getId();
    }


    @Override
    public void updateGoodsReceived(GoodsReceivedUpdateRequestDto updateRequestDto) {
        System.out.println("Update GRN ...");
        GoodsReceived goodsReceived = goodsReceivedRepo.findByIdForUpdate(updateRequestDto.getId())
                .orElseThrow(() -> new DataNotFoundException("Goods Received not found"));

        if(! goodsReceived.getFormStatus().equals(FormStatus.DRAFT.getCode()))
            throw new InvalidFormStatusException("Current form status is " + FormStatus.getDescByCode(goodsReceived.getFormStatus()));

        goodsReceived.setRemark(updateRequestDto.getRemark());

        if(updateRequestDto.getBusinessLocationId() != null)
            goodsReceived.setBusinessLocation(new  BusinessLocation(updateRequestDto.getBusinessLocationId()));

        if(updateRequestDto.getGoodsReceivedDate() != null)
            goodsReceived.setGoodsReceivedDate(updateRequestDto.getGoodsReceivedDate());

        if(CommonUtils.isValidString(updateRequestDto.getPurchaseOrderNo())) {
            PurchaseOrderDetailResponseDto purchaseOrderResponseDto = purchaseOrderApi.findByPONo(updateRequestDto.getPurchaseOrderNo());

            if (! purchaseOrderResponseDto.isValidToProcess())
                throw new InvalidFormStatusException("Current form status is" + FormStatus.getDescByCode(purchaseOrderResponseDto.getFormStatus().getCode()));

            goodsReceived.setReferenceFormNo(purchaseOrderResponseDto.getPurchaseOrderNo());

            if(itemQtyExceedThanPurchaseOrderItemQty(updateRequestDto.getItemList(), purchaseOrderResponseDto.getItemList()))
                throw new ItemQtyExceedException("GRN item qty exceed than PO items");

            if(! onlyContainPurchaseOrderItemList(updateRequestDto.getItemList(), purchaseOrderResponseDto.getItemList()))
                throw new ItemMismatchException("GRN item doesn't match with PO items");
        }


        if(CommonUtils.isValidList(updateRequestDto.getItemList())) {
            goodsReceived.updateAllItems(
                    updateRequestDto.getItemList()
                            .stream()
                            .map(GoodsReceivedMapper::toGoodsReceivedItem)
                            .toList()
            );
        }

        if(updateRequestDto.isFormSubmit()) {
            goodsReceived.setGoodsReceivedNo(formNoSequenceApi.generateNextFormNo(FormType.GOODS_RECEIVED.getCode()));
            goodsReceived.setFormStatus(evaluateFormStatus());
        }
        else {
            goodsReceived.setFormStatus(FormStatus.DRAFT.getCode());
        }

        if(approvalSettingApi.isApprovalRequired(FormType.GOODS_RECEIVED.getCode())) {
            sendPendingApprovalEvent(updateRequestDto, goodsReceived);
        }


        if(goodsReceived.getFormStatus().equals(FormStatus.COMPLETE.getCode())) { // GRN direct submit
            onGoodsReceivedFormCompletion(goodsReceived);
        }
        else {
            if(CommonUtils.isValidString(updateRequestDto.getPurchaseOrderNo())) // for every GRN submit
                purchaseOrderApi.updatePurchaseOrderFormStatus(updateRequestDto.getPurchaseOrderNo());
        }

        //This should only be called when the form is complete
//        if(CommonUtils.isValidString(updateRequestDto.getPurchaseOrderNo())) {
//            purchaseOrderApi.updatePurchaseOrderOnGRNSubmit(goodsReceived.getReferenceFormNo(),
//                    convertToReceivableQtyMap(goodsReceived),
//                    goodsReceived.getFormStatus());
//        }


        System.out.println("Update GRN End...");
    }


    @Override
    public void onFormApprovalDone(ApprovalReviewCompletionEvent event) {
        GoodsReceived goodsReceived = goodsReceivedRepo.findByIdForUpdate(event.formId())
                .orElseThrow(() -> new DataNotFoundException("Goods Received not found"));

        if(! goodsReceived.getFormStatus().equals(FormStatus.PENDING_APPROVAL.getCode())) {
            throw new InvalidFormStatusException("Current form status is invalid");
        }

        if(event.approvalStatus().equals(ApprovalStatus.APPROVED.getCode())) {
            goodsReceived.setFormStatus(FormStatus.COMPLETE.getCode());

//            if(CommonUtils.isValidString(goodsReceived.getReferenceFormNo())) {
//                purchaseOrderApi.updatePurchaseOrderOnGRNSubmit(goodsReceived.getReferenceFormNo(),
//                        convertToReceivableQtyMap(goodsReceived),
//                        goodsReceived.getFormStatus());
//            }

            onGoodsReceivedFormCompletion(goodsReceived);
        }
        else
            goodsReceived.setFormStatus(FormStatus.REJECT.getCode());

    }

    private void sendPendingApprovalEvent(FormApprovalBasedRequestDto updateRequestDto, GoodsReceived goodsReceived) {
        applicationEventPublisher.publishEvent(SubmitForApprovalEvent.builder()
                .formId(goodsReceived.getId())
                .formNo(goodsReceived.getGoodsReceivedNo())
                .approversAndLevels(updateRequestDto.getApprovalUserIdAndLevel())
                .formSubmitted(updateRequestDto.isFormSubmit())
                .formType(FormType.GOODS_RECEIVED.getCode())
                .build());
    }

    private void onGoodsReceivedFormCompletion(GoodsReceived goodsReceived) {

        if(CommonUtils.isValidString(goodsReceived.getReferenceFormNo())) {
            purchaseOrderApi.updatePurchaseOrderReceivableQty(goodsReceived.getReferenceFormNo(), convertToReceivableQtyMap(goodsReceived));
        }

        StockTransactionEvent event = StockTransactionEvent.builder()
                .formNo(goodsReceived.getGoodsReceivedNo())
                .transactionType(StockTransactionType.TRANSACTION_IN.getCode())
                .eventItems(goodsReceived.getItems()
                                .stream()
                                .map(item -> new StockEventItem(
                                        item.getItem().getId(),
                                        item.getBatch() != null ? item.getBatch().getId() : null,
                                        item.getQty()
                                ))
                                .toList())
                .businessLocationId(goodsReceived.getBusinessLocation().getId())
                .build();

        applicationEventPublisher.publishEvent(event);
    }

    private int evaluateFormStatus() {

        if(approvalSettingApi.isApprovalRequired(FormType.GOODS_RECEIVED.getCode())) {
            return FormStatus.PENDING_APPROVAL.getCode();
        }

        return FormStatus.COMPLETE.getCode();
    }

    private boolean itemQtyExceedThanPurchaseOrderItemQty(List<GoodsReceivedItemRequestDto> itemList, List<PurchaseOrderItemRequestDto> purchaseOrderItemList) {

        Map<Long, BigDecimal> purchaseOrderItemRemainingQtyMap = purchaseOrderItemList
                .stream()
                .collect(Collectors.toMap(PurchaseOrderItemRequestDto::getItemId, item -> item.getQty().subtract(item.getReceivedQty())));

        for(GoodsReceivedItemRequestDto item : itemList){
            if(item.getQty().compareTo(purchaseOrderItemRemainingQtyMap.get(item.getItemId())) > 0)
                return true;
        }

        return false;
    }

    private boolean onlyContainPurchaseOrderItemList(List<GoodsReceivedItemRequestDto> receivedItemList, List<PurchaseOrderItemRequestDto> purchaseOrderItemList) {
        Set<Long> purchaseOrderItemIdList = purchaseOrderItemList
                .stream()
                .map(PurchaseOrderItemRequestDto::getItemId)
                .collect(Collectors.toSet());

        for(GoodsReceivedItemRequestDto  item :receivedItemList) {
            if(! purchaseOrderItemIdList.contains(item.getItemId()))
                return false;
        }

        return true;
    }

    private Map<Long, BigDecimal> convertToReceivableQtyMap(GoodsReceived goodsReceived) {
        return goodsReceived.getItems()
                .stream()
                .collect(Collectors.toMap(k -> k.getItem().getId(), GoodsReceivedItem::getQty));
    }
}
