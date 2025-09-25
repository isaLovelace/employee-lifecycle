package com.lovelace.backend.controller;

import com.lovelace.backend.dto.OfficeResponse;
import com.lovelace.backend.service.OfficeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/offices")
@RequiredArgsConstructor
public class OfficeController {

    private final OfficeService service;

    @GetMapping
    public List<OfficeResponse> getAllOffices() {
        return service.getAllOffices();
    }
}
