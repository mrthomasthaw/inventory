package com.mrthaw.inventory_backend.form_approval.approval_permission;

import com.mrthaw.inventory_backend.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/approver-permissions")
@CrossOrigin(origins = "${front-end.server-address}")
@RequiredArgsConstructor
public class ApproverPermissionController {

    private final ApproverPermissionService approverPermissionService;

    @GetMapping
    public ApiResponse<List<ApproverPermissionResponseDto>> findApproverPermissionsByFormType(@RequestParam("formType") Integer formType) {
        return ApiResponse.success(approverPermissionService.findAllByFormType(formType));
    }
}
