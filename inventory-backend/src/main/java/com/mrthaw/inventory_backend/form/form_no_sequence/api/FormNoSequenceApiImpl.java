package com.mrthaw.inventory_backend.form.form_no_sequence.api;


import com.mrthaw.inventory_backend.form.form_no_sequence.service.FormNoSequenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class FormNoSequenceApiImpl implements FormNoSequenceApi {

    private final FormNoSequenceService formNoSequenceService;

    @Override
    public String generateNextFormNo(int code) {
        return formNoSequenceService.generateNextFormNo(code);
    }
}
