package com.example.rewards.controller;

import com.example.rewards.dto.PartnerRequest;
import com.example.rewards.dto.PartnerResponse;
import com.example.rewards.service.PartnerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/partners")
public class PartnerController {
    
    private final PartnerService partnerService;
    
    @Autowired
    public PartnerController(PartnerService partnerService) {
        this.partnerService = partnerService;
    }
    
    @PostMapping
    public ResponseEntity<PartnerResponse> createPartner(@Valid @RequestBody PartnerRequest request) {
        PartnerResponse response = partnerService.createPartner(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    @GetMapping
    public ResponseEntity<List<PartnerResponse>> getAllPartners() {
        List<PartnerResponse> partners = partnerService.getAllPartners();
        return ResponseEntity.ok(partners);
    }
}

