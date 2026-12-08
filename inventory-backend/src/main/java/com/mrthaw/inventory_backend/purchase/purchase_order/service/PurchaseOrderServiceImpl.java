package com.mrthaw.inventory_backend.purchase.purchase_order.service;

import com.mrthaw.inventory_backend.form.form_approval.approval.api.FormApprovalBasedRequestDto;
import com.mrthaw.inventory_backend.common.util.constant.FormStatus;
import com.mrthaw.inventory_backend.common.util.constant.FormType;
import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.common.exception.InvalidFormStatusException;
import com.mrthaw.inventory_backend.common.web.response.PageResult;

import com.mrthaw.inventory_backend.form.form_approval.approval.enum_constant.ApprovalStatus;
import com.mrthaw.inventory_backend.form.form_approval.approval.event.ApprovalReviewCompletionEvent;
import com.mrthaw.inventory_backend.form.form_approval.approval.event.SubmitForApprovalEvent;
import com.mrthaw.inventory_backend.form.form_approval.approval_setting.api.ApprovalSettingApi;
import com.mrthaw.inventory_backend.form.form_no_sequence.api.FormNoSequenceApi;
import com.mrthaw.inventory_backend.master_data.business_partner.entity.BusinessPartner;
import com.mrthaw.inventory_backend.purchase.purchase_order.dto.*;

import com.mrthaw.inventory_backend.purchase.purchase_order.entity.PurchaseOrder;
import com.mrthaw.inventory_backend.purchase.purchase_order.jpa_specification.PurchaseOrderSpecification;
import com.mrthaw.inventory_backend.purchase.purchase_order.mapper.PurchaseOrderMapper;
import com.mrthaw.inventory_backend.purchase.purchase_order.repo.PurchaseOrderRepo;
import jakarta.persistence.LockModeType;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.Map;

@Validated
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private final PurchaseOrderRepo purchaseOrderRepo;

    private final FormNoSequenceApi formNoSequenceApi;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final ApprovalSettingApi approvalSettingApi;


    @Override
    public PageResult<PurchaseOrderResponseDto> searchPurchaseOrders(PurchaseOrderSearchRequestDto searchRequestDto) {
        return PageResult.toPageResult(purchaseOrderRepo.findAll(PurchaseOrderSpecification.createSearchSpecification(searchRequestDto),
                PageResult.createPageable(searchRequestDto, Sort.by("id").descending())), PurchaseOrderMapper::toDto);
    }

    @Override
    public Long createPurchaseOrder(@Valid PurchaseOrderCreateRequestDto createRequestDto, String requestId) {

        log.info("{}.....start...createPurchaseOrder....", Thread.currentThread().getName());

        PurchaseOrder purchaseOrder = PurchaseOrder.builder()
                .purchaseDate(createRequestDto.getPurchaseDate())
                .supplier(new BusinessPartner(createRequestDto.getSupplierId()))
                .remark(createRequestDto.getRemark())
                .discountRate(createRequestDto.getDiscountRate())
                .idempotentKey(requestId)
                .build();


        if(createRequestDto.isFormSubmit()) {
            purchaseOrder.setPurchaseOrderNo(formNoSequenceApi.generateNextFormNo(FormType.PURCHASE_ORDER.getCode()));
            purchaseOrder.setFormStatus(assignFormStatusOnSubmit());

            log.info("{}.....generated form no.... {}", Thread.currentThread().getName(), purchaseOrder.getPurchaseOrderNo());
        }
        else {
            purchaseOrder.setFormStatus(FormStatus.DRAFT.getCode());
        }


        purchaseOrderRepo.save(purchaseOrder);

        purchaseOrder.addAllItems(
                createRequestDto.getItemList()
                        .stream()
                        .map(PurchaseOrderMapper::toPurchaseOrderItem)
                        .toList()
        );

        log.info("{}.....end...createPurchaseOrder....", Thread.currentThread().getName());

        if(approvalSettingApi.isApprovalRequired(FormType.PURCHASE_ORDER.getCode())) {
            sendPendingApprovalEvent(createRequestDto, purchaseOrder);
        }

        return purchaseOrder.getId();
    }


    @Override
    public void updatePurchaseOrder(@Valid PurchaseOrderUpdateRequestDto updateRequestDto) {
        PurchaseOrder purchaseOrder = purchaseOrderRepo.findById(updateRequestDto.getId())
                .orElseThrow(() -> new DataNotFoundException("Purchase order not found"));


        if(! purchaseOrder.getFormStatus().equals(FormStatus.DRAFT.getCode()))
            throw new InvalidFormStatusException("Current form status is " + FormStatus.getDescByCode(purchaseOrder.getFormStatus()));


        purchaseOrder.setDiscountRate(updateRequestDto.getDiscountRate());
        purchaseOrder.setRemark(updateRequestDto.getRemark());

        if(updateRequestDto.isFormSubmit()) {
            purchaseOrder.setPurchaseOrderNo(formNoSequenceApi.generateNextFormNo(FormType.PURCHASE_ORDER.getCode()));
            purchaseOrder.setFormStatus(assignFormStatusOnSubmit());
        }

        if(updateRequestDto.getPurchaseDate() != null) {
            purchaseOrder.setPurchaseDate(updateRequestDto.getPurchaseDate());
        }

        if(updateRequestDto.getSupplierId() != null) {
            purchaseOrder.setSupplier(new BusinessPartner(updateRequestDto.getSupplierId()));
        }

        if(! updateRequestDto.getItemList().isEmpty()) {
            purchaseOrder.updateAllItems(
                    updateRequestDto.getItemList()
                            .stream()
                            .map(PurchaseOrderMapper::toPurchaseOrderItem)
                            .toList()
            );
        }

        if(approvalSettingApi.isApprovalRequired(FormType.PURCHASE_ORDER.getCode())) {
            sendPendingApprovalEvent(updateRequestDto, purchaseOrder);
        }
    }



    @Override
    public PurchaseOrderDetailResponseDto findById(Long purchaseOrderId) {
        return purchaseOrderRepo.findById(purchaseOrderId)
                .map(PurchaseOrderMapper::toDetailDto)
                .orElseThrow(() -> new DataNotFoundException("Purchase order not found"));
    }

    @Override
    public PurchaseOrderDetailResponseDto findById(Long purchaseOrderId, LockModeType lockModeType) {
        return purchaseOrderRepo.findByIdForUpdate(purchaseOrderId, lockModeType)
                .map(PurchaseOrderMapper::toDetailDto)
                .orElseThrow(() -> new DataNotFoundException("Purchase order not found"));
    }

    @Override
    public void updatePurchaseOrderOnGRNSubmit(String purchaseOrderNo, Map<Long, BigDecimal> itemQtyMap, Integer grnFormStatus) {

        log.info("{}.....updatePurchaseOrderOnGRNSubmit start ", Thread.currentThread().getName());
        PurchaseOrder purchaseOrder = purchaseOrderRepo.findByPONoForUpdate(purchaseOrderNo)
                .orElseThrow(() -> new DataNotFoundException("Purchase order not found"));

        if(! purchaseOrder.isValidToProcess())
            throw new InvalidFormStatusException("Current form status is " + FormStatus.getDescByCode(purchaseOrder.getFormStatus()));


        if(grnFormStatus.equals(FormStatus.COMPLETE.getCode())) { // When GRN status complete i.e Direct submit then update PO status and PO item line qty
            log.info("{}.....updating po item line qty", Thread.currentThread().getName());

            purchaseOrder.updateReceivedItemQtyList(itemQtyMap);

            if(purchaseOrder.hasRemainingQty())
                purchaseOrder.setFormStatus(FormStatus.PROCESSING.getCode());
            else
                purchaseOrder.setFormStatus(FormStatus.COMPLETE.getCode());
        }
        else { // When there is GRN approval required
            purchaseOrder.setFormStatus(FormStatus.PROCESSING.getCode());
        }

        log.info("{}.....updatePurchaseOrderOnGRNSubmit end", Thread.currentThread().getName());
    }

    @Override
    public void updatePurchaseOrderReceivableQty(String purchaseOrderNo, Map<Long, BigDecimal> receivableQtyMap) {

        log.info("Update purchase order receivable qty");
        PurchaseOrder purchaseOrder = purchaseOrderRepo.findByPONoForUpdate(purchaseOrderNo)
                .orElseThrow(() -> new DataNotFoundException("Purchase order not found"));

        if(! purchaseOrder.isValidToProcess()) {
            throw new InvalidFormStatusException("Purchase order is already processed");
        }

        purchaseOrder.updateReceivedItemQtyList(receivableQtyMap);

        if(purchaseOrder.hasRemainingQty())
            purchaseOrder.setFormStatus(FormStatus.PROCESSING.getCode());
        else
            purchaseOrder.setFormStatus(FormStatus.COMPLETE.getCode());
    }

    @Override
    public void updatePurchaseOrderFormStatus(String purchaseOrderNo) {
        log.info("Update purchase order form status");

        PurchaseOrder purchaseOrder = purchaseOrderRepo.findByPONoForUpdate(purchaseOrderNo)
                .orElseThrow(() -> new DataNotFoundException("Purchase order not found"));

        if(! purchaseOrder.isValidToProcess()) {
            throw new InvalidFormStatusException("Purchase order is already processed");
        }

        purchaseOrder.setFormStatus(FormStatus.PROCESSING.getCode());
    }

    @Override
    public PurchaseOrderDetailResponseDto findByPONo(String purchaseOrderNo) {
        return purchaseOrderRepo.findByPurchaseOrderNo(purchaseOrderNo)
                .map(PurchaseOrderMapper::toDetailDto)
                .orElseThrow(() -> new DataNotFoundException("Purchase order not found"));
    }

    @Override
    public void onFormApprovalDone(ApprovalReviewCompletionEvent event) {
        // change status pending -> ready to process

        PurchaseOrder purchaseOrder = purchaseOrderRepo.findByIdForUpdate(event.formId(), LockModeType.PESSIMISTIC_WRITE)
                .orElseThrow(() -> new DataNotFoundException("PO not found"));

        if(event.approvalStatus().equals(ApprovalStatus.APPROVED.getCode()))
            purchaseOrder.setFormStatus(FormStatus.READY_TO_PROCESS.getCode());
        else
            purchaseOrder.setFormStatus(FormStatus.REJECT.getCode());
    }

    private void sendPendingApprovalEvent(FormApprovalBasedRequestDto updateRequestDto, PurchaseOrder purchaseOrder) {
        applicationEventPublisher.publishEvent(SubmitForApprovalEvent.builder()
                .formId(purchaseOrder.getId())
                .formNo(purchaseOrder.getPurchaseOrderNo())
                .approversAndLevels(updateRequestDto.getApprovalUserIdAndLevel())
                .formSubmitted(true)
                .formType(FormType.PURCHASE_ORDER.getCode())
                .build());
    }

    private Integer assignFormStatusOnSubmit() {
        if(approvalSettingApi.isApprovalRequired(FormType.PURCHASE_ORDER.getCode()))
            return FormStatus.PENDING_APPROVAL.getCode();

        return FormStatus.READY_TO_PROCESS.getCode();
    }
}
