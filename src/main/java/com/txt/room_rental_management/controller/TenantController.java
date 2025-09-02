package com.txt.room_rental_management.controller;

import com.txt.room_rental_management.dto.request.TenantRequest;
import com.txt.room_rental_management.dto.response.ApiResponse;
import com.txt.room_rental_management.dto.response.ContractResponse;
import com.txt.room_rental_management.dto.response.TenantResponse;
import com.txt.room_rental_management.entity.Tenant;
import com.txt.room_rental_management.service.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/tenants")
@RequiredArgsConstructor
@Slf4j
public class TenantController {

    private final TenantService tenantService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<TenantResponse>>> getTenants(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) String phoneNumber
    ) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<TenantResponse> tenants = tenantService.getAllTenants(pageable, fullName, phoneNumber);

        return ResponseEntity.ok(ApiResponse.success(tenants));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('STAFF')")
    public ResponseEntity<ApiResponse<TenantResponse>> createTenant(@Valid @RequestBody TenantRequest request) {
        TenantResponse tenant = tenantService.createTenant(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo khách thuê thành công", tenant));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('STAFF')")
    public ResponseEntity<ApiResponse<TenantResponse>> updateTenant(@PathVariable Long id, @Valid @RequestBody TenantRequest request) {
        TenantResponse tenant = tenantService.updateTenant(id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật khách thuê thành công",tenant));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('STAFF')")
    public ResponseEntity<ApiResponse<String>> deleteTenant(@PathVariable Long id) {
        tenantService.deleteTenant(id);
        return ResponseEntity.ok(ApiResponse.success("Xoá khách thuê thành công"));
    }

    @PostMapping("/{id}/avatar")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('STAFF')")
    public ResponseEntity<ApiResponse<String>> updateAvatar(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        tenantService.uploadAvatar(id,file);
        return ResponseEntity.ok(ApiResponse.success("Upload ảnh đại diện thành công"));
    }

    @DeleteMapping("/{id}/avatar")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or hasRole('STAFF')")
    public ResponseEntity<ApiResponse<String>> deleteAvatar(@PathVariable Long id) {
        tenantService.deleteAvatar(id);
        return ResponseEntity.ok(ApiResponse.success("Xoá ảnh đại diện thành công"));
    }

    @GetMapping("/{id}/contracts")
    public ResponseEntity<ApiResponse<List<ContractResponse>>> getTenantContracts(@PathVariable Long id) {
        List<ContractResponse> contracts = tenantService.getTenantContracts(id);
        return ResponseEntity.ok(ApiResponse.success(contracts));
    }

    @GetMapping("/{id}/active-contracts")
    public ResponseEntity<ApiResponse<List<ContractResponse>>> getActiveContracts(@PathVariable Long id) {
        List<ContractResponse> contracts = tenantService.getTenantActiveContracts(id);
        return ResponseEntity.ok(ApiResponse.success(contracts));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<TenantResponse>>> searchTenants(@RequestParam String keyword) {
        List<TenantResponse> tenants = tenantService.searchTenant(keyword);
        return ResponseEntity.ok(ApiResponse.success(tenants));
    }
}
