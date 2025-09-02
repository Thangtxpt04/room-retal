package com.txt.room_rental_management.service;

import com.txt.room_rental_management.dto.request.ContractRequest;
import com.txt.room_rental_management.dto.response.ContractResponse;
import com.txt.room_rental_management.dto.response.PaymentResponse;
import com.txt.room_rental_management.entity.*;
import com.txt.room_rental_management.exception.BadRequestException;
import com.txt.room_rental_management.exception.ResourceNotFoundException;
import com.txt.room_rental_management.mapper.ContractMapper;
import com.txt.room_rental_management.mapper.PaymentMapper;
import com.txt.room_rental_management.repository.ContractRepository;
import com.txt.room_rental_management.repository.PaymentRepository;
import com.txt.room_rental_management.repository.RoomRepository;
import com.txt.room_rental_management.repository.TenantRepository;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContractService {
    private final ContractRepository contractRepository;
    private final ContractMapper contractMapper;
    private final RoomRepository roomRepository;
    private final TenantRepository tenantRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;

    public Page<ContractResponse> getAllContracts(Pageable pageable, Long buildingId,
                                                  Long roomId, Long tenantId, String status ) {
        Specification<Contract> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (buildingId != null) {
                predicates.add(criteriaBuilder.equal(root.get("room").get("building").get("id"), buildingId));
            }

            if (roomId != null) {
                predicates.add(criteriaBuilder.equal(root.get("room").get("id"), roomId));
            }

            if (tenantId != null) {
                predicates.add(criteriaBuilder.equal(root.get("tenant").get("id"), tenantId));
            }

            if (StringUtils.hasText(status)) {
                try {
                    Contract.ContractStatus contractStatus = Contract.ContractStatus.valueOf(status.toUpperCase());
                    predicates.add(criteriaBuilder.equal(root.get("status"), contractStatus));
                } catch (IllegalArgumentException e) {
                    log.warn("Invalid contract status: {}", status);
                }
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<Contract> contracts = contractRepository.findAll(spec, pageable);
        return contracts.map(contractMapper::toResponse);
    }

    public ContractResponse getContractById(Long id) {
        Contract contract = findContractById(id);
        return contractMapper.toResponse(contract);
    }

    @Transactional
    public ContractResponse createContract(ContractRequest request) {
        log.info("Create contract request: {}", request);

        //Validate contract code uniqueness
        if(contractRepository.existsByContractCode(request.getContractCode())) {
            throw new BadRequestException("Ma hop dong da ton tai");
        }

        // Get room and tenant
        Room room = roomRepository.findById(request.getRoomId()).get();
        Tenant tenant = tenantRepository.findById(request.getTenantId()).get();

        // Check if room is available
        if(!isRoomAvailable(request.getRoomId())) {
            throw new BadRequestException("Phòng đã có người thuê");
        }

        // Validate dates
        if(request.getEndDate() == null && request.getStartDate().isAfter(request.getEndDate())) {
            throw new BadRequestException("Ngày bắt đầu không thể sau ngày kết thúc");
        }

        User currentUser = getCurrentUser();

        // Create contract
        Contract contract = contractMapper.toEntity(request);
        contract.setRoom(room);
        contract.setTenant(tenant);
        contract.setCreatedBy(currentUser);
        contract.setUpdatedBy(currentUser);
        contract.setStatus(Contract.ContractStatus.ACTIVE);

        contractRepository.save(contract);

        // Update room status to OCCUPIED
        room.setStatus(Room.RoomStatus.OCCUPIED);
        roomRepository.save(room);

        log.info("Contract created successfully: {} for room: {} tenant: {}", contract, room, tenant);
        return contractMapper.toResponse(contract);
    }

    @Transactional
    public ContractResponse updateContract(Long id, ContractRequest request) {
        log.info("Update contract request: {}", request);
        Contract contract = findContractById(id);
        if(!contract.getContractCode().equals(request.getContractCode()) && contractRepository.existsByContractCode(request.getContractCode())) {
            throw new BadRequestException("Mã hợp đồng đã tồn tại");
        }

        // If room is being changed, check availability
        if(!contract.getRoom().getId().equals(request.getRoomId())) {
            Room newRoom = findRoomById(request.getRoomId());
            if(!isRoomAvailable(request.getRoomId())) {
                throw new BadRequestException("Phòng đã có người thuê");
            }

            // Update old room status to AVAILABLE if this was only active contract
            Optional<Contract> otherActiveContract=  contractRepository.findActiveByRoomId(contract.getRoom().getId())
                    .filter(c -> !c.getId().equals(contract.getId()));

            if(otherActiveContract.isEmpty()) {
                contract.getRoom().setStatus(Room.RoomStatus.AVAILABLE);
                roomRepository.save(contract.getRoom());
            }

            // Update new room status to OCCUPIED
            roomRepository.save(newRoom);

            contract.setRoom(newRoom);
        }

        // If tenant is being changed
        if(!request.getTenantId().equals(contract.getTenant().getId())) {
            throw new BadRequestException("Không thể thay đổi người thuê");
        }

        // Update contract fields
        contractMapper.updateEntityFromRequest(request, contract);
        contract.setUpdatedBy(getCurrentUser());

        Contract updatedContract = contractRepository.save(contract);
        log.info("Contract updated: {}", updatedContract.getContractCode());
        return contractMapper.toResponse(updatedContract);
    }

    @Transactional
    public void deleteContract(Long id) {
        log.info("Delete contract request: {}", id);
        Contract contract = findContractById(id);

        // Check if contracts has payments is not in PENDING status
        List<Payment> payments = paymentRepository.findByContractId(id);
        if(!payments.isEmpty()) {
            // Check if payment is not in PENDING status
            boolean hasNonPendingPayments = payments.stream()
                    .anyMatch(payment -> payment.getStatus() != Payment.PaymentStatus.PENDING);

            if(hasNonPendingPayments) {
                throw new BadRequestException("Khong the xoa hop dong da co thanh toan");
            }

            // Delete pending payments
            paymentRepository.deleteAll(payments);
        }

        // Update room status to AVAILABLE
        Room room = contract.getRoom();
        room.setStatus(Room.RoomStatus.AVAILABLE);
        roomRepository.save(room);

        contractRepository.delete(contract);
        log.info("Contract deleted: {}", contract.getContractCode());
    }

    @Transactional
    public ContractResponse terminateContract(Long id, String reason) {
        Contract contract = findContractById(id);
        if(contract.getStatus() != Contract.ContractStatus.ACTIVE) {
            throw new BadRequestException("Chi co the ket thuc hop dong dang hoat dong");
        }

        contract.setStatus(Contract.ContractStatus.TERMINATED);
        contract.setUpdatedBy(getCurrentUser());

        // Add termination reason to notes
        String currentNotes = contract.getNotes();
        String terminationNote = "Ket thuc hop dong ngay " + LocalDate.now();
        if (StringUtils.hasText(reason)) {
            terminationNote += " " + reason;
        }
        contract.setNotes(terminationNote);

        // Update room status to AVAILABLE
        Room room = contract.getRoom();
        room.setStatus(Room.RoomStatus.AVAILABLE);
        roomRepository.save(room);

        Contract updatedContract = contractRepository.save(contract);
        log.info("Contract terminated: {}", updatedContract.getContractCode());

        return contractMapper.toResponse(updatedContract);
    }

    public List<PaymentResponse> getContractPayments(Long id) {
        // Verify contract exists
        findContractById(id);

        List<Payment> payments = paymentRepository.findByContractId(id);
        return payments.stream()
                .map(paymentMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<ContractResponse> getContractExpiringInDays(int days) {
        LocalDate endDate = LocalDate.now().plusDays(days);
        log.info("Get contract expiring in days: {} {}", endDate, days);
        List<Contract> contracts = contractRepository.findByDate(LocalDate.now(), endDate);

        return contracts.stream()
                .filter(contract -> contract.getStatus() == Contract.ContractStatus.ACTIVE)
                .map(contractMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<ContractResponse> getActiveContracts() {
        List<Contract> contracts = contractRepository.findByStatus(Contract.ContractStatus.ACTIVE);
        return contracts.stream()
                .map(contractMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<ContractResponse> getContractsByBuilding(Long buildingId) {
        List<Contract> contracts = contractRepository.findByBuildingId(buildingId);
        return contracts.stream()
                .map(contractMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<ContractResponse> getContractsByTenant(Long tenantId) {
        List<Contract> contracts = contractRepository.findByTenantId(tenantId);
        return contracts.stream()
                .map(contractMapper::toResponse)
                .collect(Collectors.toList());
    }


    public boolean isRoomAvailable(Long roomId) {
        Optional<Contract> activeContract = contractRepository.findByRoomIdAndStatus(roomId, Contract.ContractStatus.ACTIVE);
        return activeContract.isEmpty();
    }

    // Helper methods
    private Contract findContractById(Long id) {
        return contractRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contract", "id", id));
    }

    private Room findRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", id));
    }

    private Tenant findTenantById(Long id) {
        return tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", "id", id));
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
