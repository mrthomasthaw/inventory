package com.mrthaw.inventory_backend.approval;

import java.util.Map;


public interface ApprovalSettingService {

    ApprovalSettingResponseDto getApprovalSettingByFormType(Integer formType);
}
