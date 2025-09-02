package com.txt.room_rental_management.mapper;

import com.txt.room_rental_management.dto.request.ContractRequest;
import com.txt.room_rental_management.dto.response.ContractResponse;
import com.txt.room_rental_management.entity.Contract;
import org.mapstruct.*;

import java.math.BigDecimal;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ContractMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "room", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "electricityPrice", source = "electricityPrice", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "waterPrice", source = "waterPrice", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "internetFee", source = "internetFee", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "cleaningFee", source = "cleaningFee", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "depositAmount", source = "depositAmount", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "payments", ignore = true)
    Contract toEntity(ContractRequest request);

    @Mapping(source = "room.id", target = "roomId")
    @Mapping(source = "room.roomNumber", target = "roomNumber")
    @Mapping(source = "room.building.name", target = "buildingName")
    @Mapping(source = "tenant.id", target = "tenantId")
    @Mapping(source = "tenant.fullName", target = "tenantName")
    @Mapping(source = "tenant.phoneNumber", target = "tenantPhone")
    @Mapping(source = "status", target = "status", qualifiedByName = "contractStatusToString")
    @Mapping(source = "createdBy.fullName", target = "createdByName")
    ContractResponse toResponse(Contract contract);

    List<ContractResponse> toResponseList(List<Contract> contracts);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "room", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "electricityPrice", source = "electricityPrice", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "waterPrice", source = "waterPrice", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "internetFee", source = "internetFee", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "cleaningFee", source = "cleaningFee", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "depositAmount", source = "depositAmount", qualifiedByName = "doubleToDecimal")
    void updateEntityFromRequest(ContractRequest request, @MappingTarget Contract contract);

    @Named("doubleToDecimal")
    default BigDecimal doubleToDecimal(Double value) {
        return value != null ? BigDecimal.valueOf(value) : null;
    }

    @Named("contractStatusToString")
    default String contractStatusToString(Contract.ContractStatus status) {
        return status != null ? status.name() : null;
    }
}
