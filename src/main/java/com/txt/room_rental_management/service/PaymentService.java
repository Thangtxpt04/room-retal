package com.txt.room_rental_management.service;

import com.txt.room_rental_management.dto.request.PaymentRequest;
import com.txt.room_rental_management.dto.response.PaymentResponse;
import com.txt.room_rental_management.entity.Contract;
import com.txt.room_rental_management.entity.Payment;
import com.txt.room_rental_management.exception.BadRequestException;
import com.txt.room_rental_management.exception.ResourceNotFoundException;
import com.txt.room_rental_management.mapper.PaymentMapper;
import com.txt.room_rental_management.repository.ContractRepository;
import com.txt.room_rental_management.repository.PaymentRepository;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final ContractRepository contractRepository;
    private final PaymentMapper paymentMapper;

    public Page<PaymentResponse> getAllPayments(Pageable pageable, Long contractId,
                                                Long buildingId, String status, LocalDate startDate, LocalDate endDate) {
        Specification<Payment> specification = ((root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (contractId != null) {
                predicates.add(criteriaBuilder.equal(root.get("contractId"), contractId));
            }

            if (buildingId != null) {
                predicates.add(criteriaBuilder.equal(root.get("buildingId"), buildingId));
            }

            if(StringUtils.hasText(status)) {
                try {
                    Payment.PaymentStatus paymentStatus = Payment.PaymentStatus.valueOf(status.toUpperCase());
                    predicates.add(criteriaBuilder.equal(root.get("paymentStatus"), paymentStatus));
                } catch(IllegalArgumentException e) {
                    log.warn("Invalid payment status: " + status.toUpperCase());
                }
            }

            if(startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("paymentMonth"), startDate));
            }

            if(endDate != null) {
                predicates.add(criteriaBuilder.lessThan(root.get("paymentMonth"), endDate));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        });

        Page<Payment> payments = paymentRepository.findAll(specification, pageable);
        return payments.map(paymentMapper::toResponse);
    }

    public PaymentResponse getPaymentById(Long id) {
        Payment payment = findPaymentById(id);
        return paymentMapper.toResponse(payment);
    }

    @Transactional
    public PaymentResponse createPayment(PaymentRequest request) {
        log.info("Create payment request: " + request);

        if(paymentRepository.existsByPaymentCode(request.getPaymentCode())) {
            throw new BadRequestException("Ma thanh toan da ton tai");
        }

        // Contract
        Contract contract = findContractById(request.getContractId());

        // Check if payment for this month already exists
        Optional<Payment> existingPayment = paymentRepository.findByContractIdAndPaymentMonth(request.getContractId(), request.getPaymentMonth());

        if(existingPayment.isPresent()) {
            throw new BadRequestException("Hoa don thang nay da ton tai");
        }

        // Create payment
        Payment payment = paymentMapper.toEntity(request);
        payment.setContract(contract);

        // Calculate costs based on contract prices
//        calculatePaymentcosts(payment, contract);

        Payment savedPayment = paymentRepository.save(payment);
        log.info("Payment created: " + savedPayment);
        return paymentMapper.toResponse(savedPayment);
    }

    private Contract findContractById(Long contractId) {
        return contractRepository.findById(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract", "id", contractId));
    }

    private Payment findPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", id));
    }
}
