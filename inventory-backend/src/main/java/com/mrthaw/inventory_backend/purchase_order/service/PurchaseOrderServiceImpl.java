package com.mrthaw.inventory_backend.purchase_order.service;

import com.mrthaw.inventory_backend.common.dto.FormApprovalBasedRequestDto;
import com.mrthaw.inventory_backend.common.enum_constant.FormStatus;
import com.mrthaw.inventory_backend.common.enum_constant.FormType;
import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.common.exception.InvalidFormStatusException;
import com.mrthaw.inventory_backend.common.service.FormApprovalService;
import com.mrthaw.inventory_backend.common.service.FormNoSequenceService;
import com.mrthaw.inventory_backend.common.util.PageResult;

import com.mrthaw.inventory_backend.form_approval.approval.enum_constant.ApprovalStatus;
import com.mrthaw.inventory_backend.form_approval.approval.event.ApprovalReviewCompletionEvent;
import com.mrthaw.inventory_backend.form_approval.approval.event.SubmitForApprovalEvent;
import com.mrthaw.inventory_backend.form_approval.approval_setting.api.ApprovalSettingApi;
import com.mrthaw.inventory_backend.goods_received.event.GoodsReceivedEventItem;
import com.mrthaw.inventory_backend.master_data.business_partner.entity.BusinessPartner;
import com.mrthaw.inventory_backend.purchase_order.dto.*;
import com.mrthaw.inventory_backend.purchase_order.entity.PurchaseOrder;
import com.mrthaw.inventory_backend.purchase_order.event.PurchaseOrderFormApprovalEvent;
import com.mrthaw.inventory_backend.purchase_order.event.PurchaseOrderSaveEvent;
import com.mrthaw.inventory_backend.purchase_order.jpa_specification.PurchaseOrderSpecification;
import com.mrthaw.inventory_backend.purchase_order.mapper.PurchaseOrderMapper;
import com.mrthaw.inventory_backend.purchase_order.repo.PurchaseOrderRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Validated
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private final PurchaseOrderRepo purchaseOrderRepo;

    private final FormNoSequenceService formNoSequenceService;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final ApprovalSettingApi approvalSettingApi;

    @PersistenceContext
    private EntityManager entityManager;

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
                .supplier(entityManager.getReference(BusinessPartner.class, createRequestDto.getSupplierId()))
                .remark(createRequestDto.getRemark())
                .discountRate(createRequestDto.getDiscountRate())
                .idempotentKey(requestId)
                .build();


        if(createRequestDto.isFormSubmit()) {
            purchaseOrder.setPurchaseOrderNo(formNoSequenceService.generateNextFormNo(FormType.PURCHASE_ORDER.getCode()));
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

    private Map<String, Object> buildIncludedFieldsForSaveEvent(PurchaseOrder purchaseOrder) {
        String purchaseOrderNo = purchaseOrder.getPurchaseOrderNo() != null ? purchaseOrder.getPurchaseOrderNo() : "";
        String supplier = purchaseOrder.getSupplier() != null ?  purchaseOrder.getSupplier().getName() : "";

        return Map.of("purchaseOrderNo", purchaseOrderNo,
                "supplier", supplier == null ? "" : supplier,
                "purchaseDate", purchaseOrder.getPurchaseDate(),
                "totalQty", purchaseOrder.getTotalQty(),
                "totalAmount", purchaseOrder.getTotalAmount());
    }

    private Integer assignFormStatusOnSubmit() {
        if(approvalSettingApi.isApprovalRequired(FormType.PURCHASE_ORDER.getCode()))
            return FormStatus.PENDING_APPROVAL.getCode();

        return FormStatus.READY_TO_PROCESS.getCode();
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
            purchaseOrder.setPurchaseOrderNo(formNoSequenceService.generateNextFormNo(FormType.PURCHASE_ORDER.getCode()));
            purchaseOrder.setFormStatus(assignFormStatusOnSubmit());
        }

        if(updateRequestDto.getPurchaseDate() != null) {
            purchaseOrder.setPurchaseDate(updateRequestDto.getPurchaseDate());
        }

        if(updateRequestDto.getSupplierId() != null) {
            purchaseOrder.setSupplier(entityManager.getReference(BusinessPartner.class, updateRequestDto.getSupplierId()));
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

    private void sendPendingApprovalEvent(FormApprovalBasedRequestDto updateRequestDto, PurchaseOrder purchaseOrder) {
        applicationEventPublisher.publishEvent(SubmitForApprovalEvent.builder()
                .formId(purchaseOrder.getId())
                .formNo(purchaseOrder.getPurchaseOrderNo())
                .approversAndLevels(updateRequestDto.getApprovalUserIdAndLevel())
                .entityAttributes(Map.of())
                .formSubmitted(true)
                .formType(FormType.PURCHASE_ORDER.getCode())
                .build());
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
    public void updatePurchaseOrderOnGRNSubmit(String purchaseOrderNo, List<GoodsReceivedEventItem> itemList, Integer grnFormStatus) {

        log.info("{}.....updatePurchaseOrderOnGRNSubmit start ", Thread.currentThread().getName());
        PurchaseOrder purchaseOrder = purchaseOrderRepo.findByPONoForUpdate(purchaseOrderNo, LockModeType.PESSIMISTIC_WRITE)
                .orElseThrow(() -> new DataNotFoundException("Purchase order not found"));

        if(! purchaseOrder.isValidToProcess())
            throw new InvalidFormStatusException("Current form status is " + FormStatus.getDescByCode(purchaseOrder.getFormStatus()));


        if(grnFormStatus.equals(FormStatus.COMPLETE.getCode())) { // When GRN status complete i.e Direct submit then update PO status and PO item line qty
            log.info("{}.....updating po item line qty", Thread.currentThread().getName());
            Map<Long, BigDecimal> itemQtyMap = itemList.stream().collect(
                    Collectors.toMap(GoodsReceivedEventItem::itemId, GoodsReceivedEventItem::qty));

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
}
