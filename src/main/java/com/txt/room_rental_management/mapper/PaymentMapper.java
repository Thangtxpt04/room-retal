package com.txt.room_rental_management.mapper;

import com.txt.room_rental_management.dto.request.PaymentRequest;
import com.txt.room_rental_management.dto.response.PaymentResponse;
import com.txt.room_rental_management.entity.Payment;
import org.mapstruct.*;

import java.math.BigDecimal;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PaymentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "contract", ignore = true)
    @Mapping(target = "roomRent", source = "roomRent", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "electricityAmount", source = "electricityAmount", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "waterAmount", source = "waterAmount", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "electricityCost", source = "electricityCost", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "waterCost", source = "waterCost", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "internetFee", source = "internetFee", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "cleaningFee", source = "cleaningFee", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "otherFee", source = "otherFee", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "status", source = "status", qualifiedByName = "stringToPaymentStatus")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Payment toEntity(PaymentRequest request);

    @Mapping(source = "contract.id", target = "contractId")
    @Mapping(source = "contract.contractCode", target = "contractCode")
    @Mapping(source = "contract.room.roomNumber", target = "roomNumber")
    @Mapping(source = "contract.tenant.fullName", target = "tenantName")
    @Mapping(source = "status", target = "status", qualifiedByName = "paymentStatusToString")
    PaymentResponse toResponse(Payment payment);

    List<PaymentResponse> toResponseList(List<Payment> payments);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "contract", ignore = true)
    @Mapping(target = "roomRent", source = "roomRent", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "electricityAmount", source = "electricityAmount", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "waterAmount", source = "waterAmount", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "electricityCost", source = "electricityCost", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "waterCost", source = "waterCost", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "internetFee", source = "internetFee", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "cleaningFee", source = "cleaningFee", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "otherFee", source = "otherFee", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "status", source = "status", qualifiedByName = "stringToPaymentStatus")
    void updateEntityFromRequest(PaymentRequest request, @MappingTarget Payment payment);

    @Named("doubleToDecimal")
    default BigDecimal doubleToDecimal(Double value) {
        return value != null ? BigDecimal.valueOf(value) : null;
    }

    @Named("stringToPaymentStatus")
    default Payment.PaymentStatus stringToPaymentStatus(String status) {
        return status != null ? Payment.PaymentStatus.valueOf(status.toUpperCase()) : Payment.PaymentStatus.PENDING;
    }

    @Named("paymentStatusToString")
    default String paymentStatusToString(Payment.PaymentStatus status) {
        return status != null ? status.name() : null;
    }
}