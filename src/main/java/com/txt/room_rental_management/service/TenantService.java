package com.txt.room_rental_management.service;

import com.txt.room_rental_management.dto.request.TenantRequest;
import com.txt.room_rental_management.dto.response.ContractResponse;
import com.txt.room_rental_management.dto.response.TenantResponse;
import com.txt.room_rental_management.entity.Contract;
import com.txt.room_rental_management.entity.Tenant;
import com.txt.room_rental_management.entity.User;
import com.txt.room_rental_management.exception.BadRequestException;
import com.txt.room_rental_management.exception.ResourceNotFoundException;
import com.txt.room_rental_management.mapper.ContractMapper;
import com.txt.room_rental_management.mapper.TenantMapper;
import com.txt.room_rental_management.repository.ContractRepository;
import com.txt.room_rental_management.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TenantService {
    private final TenantRepository tenantRepository;
    private final TenantMapper tenantMapper;
    private final ContractRepository contractRepository;
    private final FileUploadService fileUploadService;
    private final ContractMapper contractMapper;

    public Page<TenantResponse> getAllTenants(Pageable pageable, String fullName, String phoneNumber) {
        Page<Tenant> tenants;
        if (StringUtils.hasText(fullName) && StringUtils.hasText(phoneNumber)) {
            tenants = tenantRepository.findByFilter(fullName, phoneNumber, pageable);
        } else {
            tenants = tenantRepository.findAll(pageable);
        }

        return tenants.map(this::mapToTenantResponse);
    }

    @Transactional
    public TenantResponse createTenant(TenantRequest request) {

        // Validate unique constraints
        if (tenantRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new BadRequestException("Số điện thoại đã tồn tại");
        }

        if (StringUtils.hasText(request.getIdCard()) &&
                tenantRepository.existsByIdCard(request.getIdCard())) {
            throw new BadRequestException("Số CMND/CCCD đã tồn tại");
        }

        Tenant tenant = tenantMapper.toEntity(request);
        Tenant savedTenant = tenantRepository.save(tenant);

        log.info("Tenant created: {} - {}", savedTenant.getFullName(), savedTenant.getPhoneNumber());

        return mapToTenantResponse(savedTenant);
    }

    @Transactional
    public TenantResponse updateTenant(Long id, TenantRequest request) {
        Tenant tenant = findTenantById(id);

        //Validate unique constraints(excluding current tenant
        if(!tenant.getPhoneNumber().equals(request.getPhoneNumber()) &&
            tenantRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new BadRequestException("Số điện thoại đã tồn tại");
        }

        if(StringUtils.hasText(request.getIdCard()) &&
                !request.getIdCard().equals(tenant.getIdCard()) &&
                tenantRepository.existsByIdCard(request.getIdCard())
        ) {
            throw new BadRequestException("Số CMND/CCCD đã tồn tại");
        }

        tenantMapper.updateEntityFromRequest(request, tenant);
        Tenant updatedTenant = tenantRepository.save(tenant);

        log.info("Tenant updated: {} - {}", updatedTenant.getFullName(), updatedTenant.getPhoneNumber());
        return mapToTenantResponse(updatedTenant);
    }

    @Transactional
    public void deleteTenant(Long id) {
        Tenant tenant = findTenantById(id);

        // Check if tenant has active contracts
        List<Contract> activeContracts = contractRepository.findByTenantId(id).stream()
                .filter(contract -> contract.getStatus() == Contract.ContractStatus.ACTIVE)
                .collect(Collectors.toList());

        if(!activeContracts.isEmpty()) {
            throw new BadRequestException("Không thể xoá khách thuê có hợp đồng đang hoạt động");
        }

        // Delete avatar if exists
        if(StringUtils.hasText(tenant.getAvatar())) {
            try {
                fileUploadService.deleteFile(tenant.getAvatar());
            } catch (Exception e) {
                log.warn("Failed to delete avatar file", tenant.getAvatar(), e);
            }
        }

        tenantRepository.delete(tenant);
        log.info("Tenant deleted: {} - {}", tenant.getFullName(), tenant.getPhoneNumber());
    }

    @Transactional
    public String uploadAvatar(Long tenantId, MultipartFile file) {
        Tenant tenant = findTenantById(tenantId);

        if(StringUtils.hasText(tenant.getAvatar())) {
            try {
                fileUploadService.deleteFile(tenant.getAvatar());
            } catch (Exception e) {
                log.warn("Failed to upload avatar file", tenant.getAvatar(), e);
            }
        }

        // Upload new avatar
        String avatarUrl = fileUploadService.uploadAvatar(file);
        tenant.setAvatar(avatarUrl);
        tenantRepository.save(tenant);
        log.info("Avatar uploaded for tenant: {} - URL: {}", tenant.getFullName(), avatarUrl);
        return avatarUrl;
    }

    @Transactional
    public void deleteAvatar(Long tenantId) {
        Tenant tenant = findTenantById(tenantId);
        if(!StringUtils.hasText(tenant.getAvatar())) {
            throw new BadRequestException("Khách thuê chưa có ảnh đại diện");
        }

        try {
            fileUploadService.deleteFile(tenant.getAvatar());
            tenant.setAvatar(null);
            tenantRepository.save(tenant);
        } catch (Exception e) {
            log.error("Failed to delete avatar file", tenant.getAvatar(), e);
            throw new BadRequestException("Lỗi xoá ảnh đại diện");
        }
    }

    public List<ContractResponse> getTenantContracts(Long tenantId) {
        Tenant tenant = findTenantById(tenantId);

        List<Contract> contracts = contractRepository.findByTenantId(tenantId);
        return contracts.stream()
                .map(contractMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<ContractResponse> getTenantActiveContracts(Long tenantId) {
        Tenant tenant = findTenantById(tenantId);
        List<Contract> activeContracts = contractRepository.findByTenantId(tenantId).stream()
                .filter(contract -> contract.getStatus() == Contract.ContractStatus.ACTIVE)
                .collect(Collectors.toList());

        return activeContracts.stream()
                .map(contractMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<TenantResponse> searchTenant(String keyword) {
        if(!StringUtils.hasText(keyword)) {
            return List.of();
        }

        List<Tenant> tenants = tenantRepository.findByFullNameContainingIgnoreCaseOrPhoneNumberContaining(keyword, keyword);
        return tenants.stream()
                .map(this::mapToTenantResponse)
                .collect(Collectors.toList());
    }

    private TenantResponse mapToTenantResponse(Tenant tenant) {
        TenantResponse response = tenantMapper.toResponse(tenant);

        // Add active contracts
        List<Contract> activeContracts = contractRepository.findByTenantId(tenant.getId()).stream()
                .filter(contract -> contract.getStatus() == Contract.ContractStatus.ACTIVE)
                .collect(Collectors.toList());

        response.setActiveContracts(activeContracts.stream()
                .map(contractMapper::toResponse)
                .collect(Collectors.toList()));

        return response;
    }

    private Tenant findTenantById(Long id) {
        return tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", "id", id));
    }

}
