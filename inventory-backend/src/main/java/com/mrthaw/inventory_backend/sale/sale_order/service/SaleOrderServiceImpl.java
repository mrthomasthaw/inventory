package com.mrthaw.inventory_backend.sale.sale_order.service;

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
import com.mrthaw.inventory_backend.sale.goods_issued.event.GoodsIssuedEventItem;
import com.mrthaw.inventory_backend.sale.goods_issued.event.GoodsIssuedSubmitEvent;
import com.mrthaw.inventory_backend.inventory.stock_balance.enum_constant.StockTransactionType;
import com.mrthaw.inventory_backend.inventory.stock_balance.event.StockEventItem;
import com.mrthaw.inventory_backend.inventory.stock_balance.event.StockTransactionEvent;
import com.mrthaw.inventory_backend.master_data.business_location.entity.BusinessLocation;
import com.mrthaw.inventory_backend.master_data.business_partner.entity.BusinessPartner;
import com.mrthaw.inventory_backend.sale.sale_order.dto.*;
import com.mrthaw.inventory_backend.sale.sale_order.entity.SaleOrder;
import com.mrthaw.inventory_backend.sale.sale_order.entity.SaleOrderItem;
import com.mrthaw.inventory_backend.sale.sale_order.jpa_specification.SaleOrderSpecification;
import com.mrthaw.inventory_backend.sale.sale_order.mapper.SaleOrderMapper;
import com.mrthaw.inventory_backend.sale.sale_order.repo.SaleOrderRepo;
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

@Transactional
@Service
@RequiredArgsConstructor
public class SaleOrderServiceImpl implements SaleOrderService {

    private final SaleOrderRepo saleOrderRepo;

    private final FormNoSequenceApi formNoSequenceApi;

    private final ApprovalSettingApi approvalSettingApi;

    private final ApplicationEventPublisher eventPublisher;

    @Override
    public PageResult<SaleOrderResponseDto> searchSaleOrders(SaleOrderSearchRequestDto searchDto) {
        return PageResult.toPageResult(saleOrderRepo.findAll(SaleOrderSpecification.createSearchSpecification(searchDto),
                PageResult.createPageable(searchDto, Sort.by("id").descending())), SaleOrderMapper::toDto);
    }

    @Override
    public Long createSaleOrder(SaleOrderCreateRequestDto createRequestDto, String requestId) {

        SaleOrder saleOrder = SaleOrder.builder()
                .saleOrderDate(createRequestDto.getSaleOrderDate())
                .customer(new BusinessPartner(createRequestDto.getCustomerId()))
                .idempotentKey(requestId)
                .businessLocation(new BusinessLocation(createRequestDto.getBusinessLocationId()))
                .totalAmount(BigDecimal.ZERO)
                .totalQty(BigDecimal.ZERO)
                .discountRate(createRequestDto.getDiscountRate())
                .discountAmount(BigDecimal.ZERO)
                .remark(createRequestDto.getRemark())
                .build();

        saleOrderRepo.save(saleOrder);

        saleOrder.addAllItems(createRequestDto.getItemList()
                .stream()
                .map(SaleOrderMapper::toItem)
                .toList());

        if(createRequestDto.isFormSubmit()) {
            saleOrder.setSaleOrderNo(formNoSequenceApi.generateNextFormNo(FormType.SALE_ORDER.getCode()));
            saleOrder.setFormStatus(evaluateFormStatus());

            sendPendingStockTransactionEvent(saleOrder);

        }
        else {
            saleOrder.setFormStatus(FormStatus.DRAFT.getCode());
        }

        if(approvalSettingApi.isApprovalRequired(FormType.SALE_ORDER.getCode())) {
            sendFormSubmitApprovalEvent(createRequestDto, saleOrder);
        }

        return saleOrder.getId();
    }

    @Override
    public void updateSaleOrder(SaleOrderUpdateRequestDto updateRequestDto) {
        SaleOrder saleOrder = saleOrderRepo.findById(updateRequestDto.getId())
                .orElseThrow(() -> new DataNotFoundException("Sale Order not found"));

        if(saleOrder.getFormStatus() != FormStatus.DRAFT.getCode())
            throw new InvalidFormStatusException("Current form status is " + FormStatus.getDescByCode(saleOrder.getFormStatus()));

        saleOrder.setDiscountRate(saleOrder.getDiscountRate());
        saleOrder.setRemark(updateRequestDto.getRemark());

        if(updateRequestDto.getCustomerId() != null)
            saleOrder.setCustomer(new BusinessPartner(updateRequestDto.getCustomerId()));

        if(updateRequestDto.getSaleOrderDate() != null)
            saleOrder.setSaleOrderDate(updateRequestDto.getSaleOrderDate());

        if(CommonUtils.isValidList(updateRequestDto.getItemList())) {
            saleOrder.updateAllItems(updateRequestDto.getItemList()
                    .stream()
                    .map(SaleOrderMapper::toItem)
                    .toList());
        }

        if(updateRequestDto.getBusinessLocationId() != null)
            saleOrder.setBusinessLocation(new BusinessLocation(updateRequestDto.getBusinessLocationId()));


        if(updateRequestDto.isFormSubmit()) {
            saleOrder.setSaleOrderNo(formNoSequenceApi.generateNextFormNo(FormType.SALE_ORDER.getCode()));
            saleOrder.setFormStatus(evaluateFormStatus());

            sendPendingStockTransactionEvent(saleOrder);
        }
        else {
            saleOrder.setFormStatus(FormStatus.DRAFT.getCode());
        }

        if(approvalSettingApi.isApprovalRequired(FormType.SALE_ORDER.getCode())) {
            sendFormSubmitApprovalEvent(updateRequestDto, saleOrder);
        }
    }

    private Integer evaluateFormStatus() {
        if(approvalSettingApi.isApprovalRequired(FormType.SALE_ORDER.getCode()))
            return FormStatus.PENDING_APPROVAL.getCode();

        return FormStatus.READY_TO_PROCESS.getCode();
    }


    @Override
    public SaleOrderDetailResponseDto findById(Long id) {
        return saleOrderRepo.findById(id)
                .map(SaleOrderMapper::toDetailDto)
                .orElseThrow(() -> new DataNotFoundException("Sale order not found"));
    }

    @Override
    public SaleOrderDetailResponseDto findBySONo(String formNo, LockMode lockMode) {
        return saleOrderRepo.findBySaleOrderNo(formNo, lockMode)
                .map(SaleOrderMapper::toDetailDto)
                .orElseThrow(() -> new DataNotFoundException("Sale order not found"));
    }


    @Override
    public void updateSaleOrderOnGoodsIssuedSubmit(GoodsIssuedSubmitEvent event) {

        SaleOrder saleOrder = saleOrderRepo.findBySaleOrderNo(event.referenceFormNo(), LockMode.PESSIMISTIC_WRITE)
                .orElseThrow(() -> new  DataNotFoundException("Sale Order not found"));

        if(! saleOrder.isValidFormStatusToProcess())
            throw new  InvalidFormStatusException("Invalid form status");

        System.out.println("Go ahead");

        List<SaleOrderItem> saleOrderItemList = saleOrder.getAllItems();
        // check if the issued item list ids match with sale order item list

        if(! checkItemMismatchBetweenSaleOrderItemList(event, saleOrderItemList))
            throw new ItemMismatchException("Goods issued item mismatch with sale order item list");

        // check if the issued item list ids match with sale order item list

        // check if item qty greater than sale order item list
        if(! checkItemQtyExceedThanSaleOrderItemList(event, saleOrderItemList))
            throw new ItemQtyExceedException("Goods issued item qty exceed than sale order item qty");
        // check if item qty greater than sale order item list

        //Update issued qty

        Map<Long, BigDecimal> itemQtyMap = event.itemList()
                .stream()
                .collect(Collectors.toMap((GoodsIssuedEventItem::itemId), GoodsIssuedEventItem::qty));

        saleOrder.updateAllItemsIssuedQty(itemQtyMap);
        //Update issued qty

        //update sale order item qty (issued qty)
        //update sale order form status

        if(saleOrder.hasRemainingQty())
            saleOrder.setFormStatus(FormStatus.PROCESSING.getCode());
        else
            saleOrder.setFormStatus(FormStatus.COMPLETE.getCode());


    }

    @Override
    public void updateSaleOrderRemainingItemQty(String saleOrderNo, Map<Long, BigDecimal> remainingQtyMap) {
        SaleOrder saleOrder = saleOrderRepo.findBySaleOrderNo(saleOrderNo, LockMode.PESSIMISTIC_WRITE)
                .orElseThrow(() -> new  DataNotFoundException("Sale Order not found"));

        if(! saleOrder.isValidFormStatusToProcess())
            throw new  InvalidFormStatusException("Invalid form status");

        saleOrder.updateAllItemsIssuedQty(remainingQtyMap);

        if(saleOrder.hasRemainingQty())
            saleOrder.setFormStatus(FormStatus.PROCESSING.getCode());
        else
            saleOrder.setFormStatus(FormStatus.COMPLETE.getCode());
    }

    @Override
    public void updateSaleOrderStatus(String saleOrderNo) {
        SaleOrder saleOrder = saleOrderRepo.findBySaleOrderNo(saleOrderNo, LockMode.PESSIMISTIC_WRITE)
                .orElseThrow(() -> new  DataNotFoundException("Sale Order not found"));

        if(! saleOrder.isValidFormStatusToProcess())
            throw new  InvalidFormStatusException("Invalid form status");

        saleOrder.setFormStatus(FormStatus.PROCESSING.getCode());
    }

    private boolean checkItemQtyExceedThanSaleOrderItemList(GoodsIssuedSubmitEvent event, List<SaleOrderItem> saleOrderItemList) {

        Map<Long, BigDecimal> itemQtyMap = saleOrderItemList
                .stream()
                .collect(Collectors.toMap((k -> k.getItem().getId()),
                        v ->
                                v.getQty().subtract(v.getIssuedQty() == null ?
                                        BigDecimal.ZERO : v.getIssuedQty())));


        for(GoodsIssuedEventItem eventItem : event.itemList()) {
            BigDecimal remainingQty = itemQtyMap.get(eventItem.itemId());
            BigDecimal issuedQty = eventItem.qty();

            if(remainingQty == null || issuedQty == null) continue;

            if(issuedQty.compareTo(remainingQty) > 0)
                return false;
        }

        return true;
    }

    private boolean checkItemMismatchBetweenSaleOrderItemList(GoodsIssuedSubmitEvent event, List<SaleOrderItem> saleOrderItemList) {

        Set<Long> itemIdSet = saleOrderItemList.stream()
                .map(i -> i.getItem().getId())
                .collect(Collectors.toSet());

        for(GoodsIssuedEventItem eventItem : event.itemList()) {
            if(! itemIdSet.contains(eventItem.itemId()))
                return false;
        }

        return true;
    }

    private void sendFormSubmitApprovalEvent(FormApprovalBasedRequestDto requestDto, SaleOrder saleOrder) {
        eventPublisher.publishEvent(SubmitForApprovalEvent.builder()
                .formId(saleOrder.getId())
                .formNo(saleOrder.getSaleOrderNo())
                .formType(FormType.SALE_ORDER.getCode())
                .approversAndLevels(requestDto.getApprovalUserIdAndLevel())
                .formSubmitted(requestDto.isFormSubmit())
                .build());
    }

    private void sendPendingStockTransactionEvent(SaleOrder saleOrder) {
        eventPublisher.publishEvent(StockTransactionEvent.builder()
                .formNo(saleOrder.getSaleOrderNo())
                .businessLocationId(saleOrder.getBusinessLocation().getId())
                .eventItems(saleOrder.getAllItems()
                        .stream()
                        .map(soItem -> new StockEventItem(
                                soItem.getItem().getId(),
                                soItem.getBatch() != null ? soItem.getBatch().getId() : null,
                                soItem.getQty()
                        )).toList()
                )
                .transactionType(StockTransactionType.TRANSACTION_PENDING.getCode())
                .build());
    }

    @Override
    public void onFormApprovalDone(ApprovalReviewCompletionEvent event) {
        SaleOrder saleOrder = saleOrderRepo.findByIdForUpdate(event.formId())
                .orElseThrow(() -> new DataNotFoundException("Sale Order not found"));

        if(! saleOrder.getFormStatus().equals(FormStatus.PENDING_APPROVAL.getCode())) {
            throw new InvalidFormStatusException("Current form status is invalid");
        }

        if(event.approvalStatus().equals(ApprovalStatus.APPROVED.getCode())) {
            saleOrder.setFormStatus(FormStatus.READY_TO_PROCESS.getCode());
        }
        else {
            saleOrder.setFormStatus(FormStatus.REJECT.getCode());

            eventPublisher.publishEvent(StockTransactionEvent.builder()
                    .formNo(saleOrder.getSaleOrderNo())
                    .businessLocationId(saleOrder.getBusinessLocation().getId())
                    .eventItems(saleOrder.getAllItems()
                            .stream()
                            .map(soItem -> new StockEventItem(
                                    soItem.getItem().getId(),
                                    soItem.getBatch() != null ? soItem.getBatch().getId() : null,
                                    soItem.getQty()
                            )).toList()
                    )
                    .transactionType(StockTransactionType.TRANSACTION_PENDING_ROLLBACK.getCode())
                    .build());
        }
    }
}
