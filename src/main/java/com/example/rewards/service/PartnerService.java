package com.example.rewards.service;

import com.example.rewards.dto.PartnerRequest;
import com.example.rewards.dto.PartnerResponse;
import com.example.rewards.exception.NotFoundException;
import com.example.rewards.model.Partner;
import com.example.rewards.repository.PartnerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PartnerService {
    
    private final PartnerRepository partnerRepository;
    
    @Autowired
    public PartnerService(PartnerRepository partnerRepository) {
        this.partnerRepository = partnerRepository;
    }
    
    @Transactional
    public PartnerResponse createPartner(PartnerRequest request) {
        // Check if code already exists
        if (partnerRepository.findByCode(request.getCode()).isPresent()) {
            throw new IllegalArgumentException("Partner code already exists: " + request.getCode());
        }
        
        Partner partner = new Partner(request.getName(), request.getCode());
        partner = partnerRepository.save(partner);
        
        return toPartnerResponse(partner);
    }
    
    public List<PartnerResponse> getAllPartners() {
        return partnerRepository.findAll().stream()
            .map(this::toPartnerResponse)
            .collect(Collectors.toList());
    }
    
    public Partner getPartnerEntity(UUID partnerId) {
        return partnerRepository.findById(partnerId)
            .orElseThrow(() -> new NotFoundException("Partner not found with id: " + partnerId));
    }
    
    private PartnerResponse toPartnerResponse(Partner partner) {
        return new PartnerResponse(
            partner.getId(),
            partner.getName(),
            partner.getCode(),
            partner.getCreatedAt()
        );
    }
}

