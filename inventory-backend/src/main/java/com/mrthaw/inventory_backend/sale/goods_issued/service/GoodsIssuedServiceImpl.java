package com.mrthaw.inventory_backend.sale.goods_issued.service;

import com.mrthaw.inventory_backend.common.exception.ItemMismatchException;
import com.mrthaw.inventory_backend.common.exception.ItemQtyExceedException;
import com.mrthaw.inventory_backend.common.util.CommonUtils;
import com.mrthaw.inventory_backend.common.util.constant.FormStatus;
import com.mrthaw.inventory_backend.common.util.constant.FormType;
import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.common.exception.InvalidFormStatusException;
import com.mrthaw.inventory_backend.common.web.request.CommonItemListRequestDto;
import com.mrthaw.inventory_backend.form.form_approval.approval.api.FormApprovalBasedRequestDto;
import com.mrthaw.inventory_backend.form.form_approval.approval.enum_constant.ApprovalStatus;
import com.mrthaw.inventory_backend.form.form_approval.approval.event.ApprovalReviewCompletionEvent;
import com.mrthaw.inventory_backend.form.form_approval.approval.event.SubmitForApprovalEvent;
import com.mrthaw.inventory_backend.form.form_approval.approval_setting.api.ApprovalSettingApi;
import com.mrthaw.inventory_backend.form.form_no_sequence.api.FormNoSequenceApi;
import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.sale.goods_issued.dto.*;
import com.mrthaw.inventory_backend.sale.goods_issued.entity.GoodsIssued;
import com.mrthaw.inventory_backend.sale.goods_issued.entity.GoodsIssuedItem;
import com.mrthaw.inventory_backend.sale.goods_issued.jpa_specification.GoodsIssuedSpecification;
import com.mrthaw.inventory_backend.sale.goods_issued.mapper.GoodsIssuedMapper;
import com.mrthaw.inventory_backend.sale.goods_issued.repo.GoodsIssuedRepo;
import com.mrthaw.inventory_backend.inventory.stock_balance.enum_constant.StockTransactionType;
import com.mrthaw.inventory_backend.inventory.stock_balance.event.StockEventItem;
import com.mrthaw.inventory_backend.inventory.stock_balance.event.StockTransactionEvent;
import com.mrthaw.inventory_backend.master_data.business_location.entity.BusinessLocation;
import com.mrthaw.inventory_backend.sale.sale_order.api.SaleOrderApi;
import com.mrthaw.inventory_backend.sale.sale_order.dto.SaleOrderDetailResponseDto;
import com.mrthaw.inventory_backend.sale.sale_order.dto.SaleOrderRequestItemDto;
import lombok.RequiredArgsConstructor;
import org.hibernate.LockMode;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class GoodsIssuedServiceImpl implements GoodsIssuedService {

    private final GoodsIssuedRepo goodsIssuedRepo;

    private final FormNoSequenceApi formNoSequenceApi;

    private final SaleOrderApi saleOrderApi;

    private final ApplicationEventPublisher eventPublisher;

    private final ApprovalSettingApi approvalSettingApi;

    @Override
    public Long createGoodsIssued(GoodsIssuedCreateRequestDto createRequestDto, String requestId) {

        GoodsIssued goodsIssued = GoodsIssued.builder()
                .referenceFormNo(createRequestDto.getReferenceFormNo())
                .goodsIssuedDate(createRequestDto.getGoodsIssuedDate())
                .businessLocation(new BusinessLocation(createRequestDto.getBusinessLocationId()))
                .remark(createRequestDto.getRemark())
                .idempotentKey(requestId)
                .build();

        if(CommonUtils.isValidString(createRequestDto.getReferenceFormNo())) {
            SaleOrderDetailResponseDto saleOrderResponseDto = saleOrderApi.findBySONo(createRequestDto.getReferenceFormNo(), LockMode.PESSIMISTIC_WRITE);

            if(! saleOrderResponseDto.isValidFormStatusToProcess())
                throw new InvalidFormStatusException("Current form status is " + saleOrderResponseDto.getFormStatus().getDesc());


            if(! checkItemMismatchBetweenSaleOrderItemList(createRequestDto.getItemList(), saleOrderResponseDto.getItemList()))
                throw new ItemMismatchException("Goods issued item list don't match with sale order item list");


            if(! checkItemQtyExceedThanSaleOrderItemList(createRequestDto.getItemList(), saleOrderResponseDto.getItemList()))
                throw new ItemQtyExceedException("Goods issued item qty exceed than sale order item qty");
        }

        if(createRequestDto.isFormSubmit()) {
            goodsIssued.setGoodsIssuedNo(formNoSequenceApi.generateNextFormNo(FormType.GOODS_ISSUED.getCode()));
            goodsIssued.setFormStatus(evaluateFormStatus());
        }
        else {
            goodsIssued.setFormStatus(FormStatus.DRAFT.getCode());
        }

        goodsIssuedRepo.save(goodsIssued);

//        if(CommonUtils.isValidString(createRequestDto.getReferenceFormNo())) {
//            if(goodsIssued.getFormStatus().equals(FormStatus.COMPLETE.getCode())){
//                saleOrderApi.updateSaleOrderRemainingItemQty(goodsIssued.getGoodsIssuedNo(), convertToIssuedQtyMap(createRequestDto.getItemList()));
//
//                sendTransactionOutEvent(goodsIssued);
//            }
//            else {
//                saleOrderApi.updateSaleOrderStatus(goodsIssued.getReferenceFormNo());
//            }
//        }

        if(approvalSettingApi.isApprovalRequired(FormType.GOODS_ISSUED.getCode()))
            sendPendingApprovalEvent(createRequestDto, goodsIssued);

        goodsIssued.addAllItem(
                createRequestDto.getItemList()
                        .stream()
                        .map(GoodsIssuedMapper::toItem)
                        .toList()
        );

        checkGoodsIssuedFormStatusCompletion(createRequestDto.getItemList(), goodsIssued);

        return goodsIssued.getId();
    }




    @Override
    public void updateGoodsIssued(GoodsIssuedUpdateRequestDto updateRequestDto, String requestId) {

        GoodsIssued goodsIssued = goodsIssuedRepo.findByIdForUpdate(updateRequestDto.getId())
                .orElseThrow(() -> new DataNotFoundException("Goods issued not found"));

        goodsIssued.setRemark(updateRequestDto.getRemark());

        if(updateRequestDto.getGoodsIssuedDate() != null)
            goodsIssued.setGoodsIssuedDate(updateRequestDto.getGoodsIssuedDate());

        if(updateRequestDto.getBusinessLocationId() != null)
            goodsIssued.setBusinessLocation(new BusinessLocation(updateRequestDto.getBusinessLocationId()));

        if(CommonUtils.isValidString(updateRequestDto.getReferenceFormNo())) {
            SaleOrderDetailResponseDto saleOrderResponseDto = saleOrderApi.findBySONo(updateRequestDto.getReferenceFormNo(), LockMode.PESSIMISTIC_WRITE);

            if(! saleOrderResponseDto.isValidFormStatusToProcess())
                throw new InvalidFormStatusException("Current form status is " + saleOrderResponseDto.getFormStatus().getDesc());


            if(! checkItemMismatchBetweenSaleOrderItemList(updateRequestDto.getItemList(), saleOrderResponseDto.getItemList()))
                throw new ItemMismatchException("Goods issued item list don't match with sale order item list");


            if(! checkItemQtyExceedThanSaleOrderItemList(updateRequestDto.getItemList(), saleOrderResponseDto.getItemList()))
                throw new ItemQtyExceedException("Goods issued item qty exceed than sale order item qty");

        }

        if(updateRequestDto.isFormSubmit()) {
            goodsIssued.setGoodsIssuedNo(formNoSequenceApi.generateNextFormNo(FormType.GOODS_ISSUED.getCode()));
            goodsIssued.setFormStatus(evaluateFormStatus());
        }
        else {
            goodsIssued.setFormStatus(FormStatus.DRAFT.getCode());
        }

//        if(CommonUtils.isValidString(updateRequestDto.getReferenceFormNo())) {
//            if(goodsIssued.getFormStatus().equals(FormStatus.COMPLETE.getCode())){
//                saleOrderApi.updateSaleOrderRemainingItemQty(goodsIssued.getGoodsIssuedNo(), convertToIssuedQtyMap(updateRequestDto.getItemList()));
//
//                sendTransactionOutEvent(goodsIssued);
//            }
//            else {
//                saleOrderApi.updateSaleOrderStatus(goodsIssued.getReferenceFormNo());
//            }
//        }

        if(approvalSettingApi.isApprovalRequired(FormType.GOODS_ISSUED.getCode()))
            sendPendingApprovalEvent(updateRequestDto, goodsIssued);


        if(CommonUtils.isValidList(updateRequestDto.getItemList())) {
            goodsIssued.updateAllItem(
                    updateRequestDto.getItemList()
                            .stream()
                            .map(GoodsIssuedMapper::toItem)
                            .toList()
            );
        }

        checkGoodsIssuedFormStatusCompletion(updateRequestDto.getItemList(), goodsIssued);

    }

    private void checkGoodsIssuedFormStatusCompletion(List<GoodsIssuedItemRequestDto> itemList, GoodsIssued goodsIssued) {
        if(goodsIssued.getFormStatus().equals(FormStatus.COMPLETE.getCode())) {
            if(CommonUtils.isValidString(goodsIssued.getReferenceFormNo())) {
                saleOrderApi.updateSaleOrderRemainingItemQty(goodsIssued.getReferenceFormNo(), convertToIssuedQtyMap(itemList));

                sendTransactionOutEvent(goodsIssued); // subtract from pending
            }
            else {
                sendTransactionOutDirectEvent(goodsIssued); // subtract directly from available
            }
        }
        else {
            if(CommonUtils.isValidString(goodsIssued.getReferenceFormNo())) {
                saleOrderApi.updateSaleOrderStatus(goodsIssued.getReferenceFormNo());
            }
        }
    }

    private void sendTransactionOutDirectEvent(GoodsIssued goodsIssued) {
        eventPublisher.publishEvent(StockTransactionEvent.builder()
                        .formNo(goodsIssued.getGoodsIssuedNo())
                        .businessLocationId(goodsIssued.getBusinessLocation().getId())
                        .transactionType(StockTransactionType.TRANSACTION_OUT_DIRECT.getCode())
                        .eventItems(goodsIssued.getAllItems()
                                .stream()
                                .map(i -> new StockEventItem(
                                        i.getItem().getId(),
                                        i.getBatch() != null ? i.getBatch().getId() : null,
                                        i.getQty()
                                ))
                                .toList())
                .build());
    }

    @Override
    public PageResult<GoodsIssuedResponseDto> searchGoodsIssueds(GoodsIssuedSearchRequestDto searchDto) {
        return PageResult.toPageResult(goodsIssuedRepo.findAll(GoodsIssuedSpecification.createSearchSpecification(searchDto),
                PageResult.createPageable(searchDto, Sort.by("id").descending())), GoodsIssuedMapper::toDto);
    }

    @Override
    public GoodsIssuedDetailResponseDto findById(Long id) {
        return goodsIssuedRepo.findById(id)
                .map(GoodsIssuedMapper::toDetailDto)
                .orElseThrow(() -> new DataNotFoundException("Goods Issued not found"));
    }

    private void sendPendingApprovalEvent(FormApprovalBasedRequestDto updateRequestDto, GoodsIssued goodsIssued) {
        eventPublisher.publishEvent(SubmitForApprovalEvent.builder()
                .formId(goodsIssued.getId())
                .formNo(goodsIssued.getGoodsIssuedNo())
                .approversAndLevels(updateRequestDto.getApprovalUserIdAndLevel())
                .formSubmitted(updateRequestDto.isFormSubmit())
                .formType(FormType.GOODS_ISSUED.getCode())
                .build());
    }

    private boolean checkItemQtyExceedThanSaleOrderItemList(List<GoodsIssuedItemRequestDto> itemList, List<SaleOrderRequestItemDto> saleOrderItemList) {

        Map<Long, BigDecimal> itemQtyMap = saleOrderItemList
                .stream()
                .collect(Collectors.toMap((CommonItemListRequestDto::getItemId),
                        SaleOrderRequestItemDto::getRemainingQty));


        for(GoodsIssuedItemRequestDto item : itemList) {
            BigDecimal remainingQty = itemQtyMap.get(item.getItemId());
            BigDecimal issuedQty = item.getQty();

            if(remainingQty == null || issuedQty == null) continue;

            if(issuedQty.compareTo(remainingQty) > 0)
                return false;
        }

        return true;
    }

    private boolean checkItemMismatchBetweenSaleOrderItemList(List<GoodsIssuedItemRequestDto> itemList, List<SaleOrderRequestItemDto> saleOrderItemList) {

        Set<Long> itemIdSet = saleOrderItemList.stream()
                .map(CommonItemListRequestDto::getItemId)
                .collect(Collectors.toSet());

        for(GoodsIssuedItemRequestDto item : itemList) {
            if(! itemIdSet.contains(item.getItemId()))
                return false;
        }

        return true;
    }

    private Map<Long, BigDecimal> convertToIssuedQtyMap(List<GoodsIssuedItemRequestDto> itemList) {
        return itemList
                .stream()
                .collect(Collectors.toMap(CommonItemListRequestDto::getItemId,
                        CommonItemListRequestDto::getQty));
    }

    private Integer evaluateFormStatus() {
        if(approvalSettingApi.isApprovalRequired(FormType.GOODS_ISSUED.getCode()))
            return FormStatus.PENDING_APPROVAL.getCode();

        return FormStatus.COMPLETE.getCode();
    }

    @Override
    public void onFormApprovalDone(ApprovalReviewCompletionEvent event) {
        // form status -> complete / reject
        // update so item remaining qty
        // send stock transaction event

        GoodsIssued goodsIssued = goodsIssuedRepo.findByIdForUpdate(event.formId())
                .orElseThrow(() -> new DataNotFoundException("Goods Issued not found"));

        if(event.approvalStatus().equals(ApprovalStatus.APPROVED.getCode())) {
            goodsIssued.setFormStatus(FormStatus.COMPLETE.getCode());

            if(CommonUtils.isValidString(goodsIssued.getReferenceFormNo())) {
                saleOrderApi.updateSaleOrderRemainingItemQty(goodsIssued.getReferenceFormNo(), goodsIssued.getAllItems()
                        .stream()
                        .collect(Collectors.toMap(i -> i.getItem().getId(),
                                GoodsIssuedItem::getQty)));

                sendTransactionOutEvent(goodsIssued);
            }
            else {
                sendTransactionOutDirectEvent(goodsIssued);
            }

        }
        else {
            goodsIssued.setFormStatus(FormStatus.REJECT.getCode());
        }
    }

    private void sendTransactionOutEvent(GoodsIssued goodsIssued) {
        eventPublisher.publishEvent(StockTransactionEvent.builder()
                        .formNo(goodsIssued.getGoodsIssuedNo())
                        .transactionType(StockTransactionType.TRANSACTION_OUT.getCode())
                        .businessLocationId(goodsIssued.getBusinessLocation().getId())
                        .eventItems(goodsIssued.getAllItems()
                                .stream()
                                .map(item -> {
                                    return new StockEventItem(
                                      item.getItem().getId(),
                                      item.getBatch() != null ? item.getBatch().getId() : null,
                                      item.getQty()
                                    );
                                }).toList()
                        )
                .build());
    }
}
