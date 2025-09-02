package com.txt.room_rental_management.controller;

import com.txt.room_rental_management.dto.request.ContractRequest;
import com.txt.room_rental_management.dto.response.ApiResponse;
import com.txt.room_rental_management.dto.response.ContractResponse;
import com.txt.room_rental_management.dto.response.PaymentResponse;
import com.txt.room_rental_management.entity.Contract;
import com.txt.room_rental_management.service.ContractService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contracts")
public class ContractController {

    private final ContractService contractService;

    public ContractController(ContractService contractService) {
        this.contractService = contractService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ContractResponse>>> getAllContracts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) Long tenantId,
            @RequestParam(required = false) String status
    ) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<ContractResponse> contracts = contractService.getAllContracts(pageable, buildingId, roomId, tenantId, status);

        return ResponseEntity.ok(ApiResponse.success(contracts));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ContractResponse>> getContractById(@RequestParam Long id) {
        ContractResponse contractResponse = contractService.getContractById(id);
        return ResponseEntity.ok(ApiResponse.success(contractResponse));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGE') or hasRole('STAFF')")
    public ResponseEntity<ApiResponse<ContractResponse>> createContract(@Valid @RequestBody ContractRequest request) {
        ContractResponse contractResponse = contractService.createContract(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Tạo hợp đồng thành công",contractResponse));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGE') or hasRole('STAFF')")
    public ResponseEntity<ApiResponse<ContractResponse>> updateContract(@PathVariable Long id,@Valid @RequestBody ContractRequest request) {
        ContractResponse contractResponse = contractService.updateContract(id, request);
        return ResponseEntity.ok(ApiResponse.success(contractResponse));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGE') or hasRole('STAFF')")
    public ResponseEntity<ApiResponse<String>> deleteContract(@PathVariable Long id) {
        contractService.deleteContract(id);
        return ResponseEntity.ok(ApiResponse.success("Xoa hop dong thanh cong", "Contract deleted successfully"));
    }

    @PutMapping("/{id}/terminate")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGE') or hasRole('STAFF')")
    public ResponseEntity<ApiResponse<String>> terminateContract(@PathVariable Long id, @RequestBody String reason) {
        contractService.terminateContract(id, reason);
        return ResponseEntity.ok(ApiResponse.success("Ket thuc hop dong thanh cong", "Contract terminated successfully"));
    }

    @GetMapping("/{id}/payments")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getContractPayments(@PathVariable Long id) {
        List<PaymentResponse> payments = contractService.getContractPayments(id);
        return ResponseEntity.ok(ApiResponse.success(payments));
    }

    @GetMapping("/expiring")
    public ResponseEntity<ApiResponse<List<ContractResponse>>> getContractExpiring(@RequestParam(defaultValue = "30") int days) {
        List<ContractResponse> contracts = contractService.getContractExpiringInDays(days);
        return ResponseEntity.ok(ApiResponse.success(contracts));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<ContractResponse>>> getContractActive() {
        List<ContractResponse> contracts = contractService.getActiveContracts();
        return ResponseEntity.ok(ApiResponse.success(contracts));
    }

    @GetMapping("/building/{id}")
    public ResponseEntity<ApiResponse<List<ContractResponse>>> getContractByBuilding(@PathVariable Long id) {
        List<ContractResponse> contracts = contractService.getContractsByBuilding(id);
        return ResponseEntity.ok(ApiResponse.success(contracts));
    }

    @GetMapping("/tenant/{id}")
    public ResponseEntity<ApiResponse<List<ContractResponse>>> getContractByTenant(@PathVariable Long id) {
        List<ContractResponse> contracts = contractService.getContractsByTenant(id);
        return ResponseEntity.ok(ApiResponse.success(contracts));
    }

    @GetMapping("/check-room-availability/{roomId}")
    public ResponseEntity<ApiResponse<Boolean>> checkRoomAvailability(@PathVariable Long roomId) {
        boolean isAvailable = contractService.isRoomAvailable(roomId);
        return ResponseEntity.ok(ApiResponse.success(isAvailable));
    }
}
