package com.txt.room_rental_management.mapper;

import com.txt.room_rental_management.dto.request.TenantRequest;
import com.txt.room_rental_management.dto.response.TenantResponse;
import com.txt.room_rental_management.entity.Tenant;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TenantMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "avatar", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "contracts", ignore = true)
    Tenant toEntity(TenantRequest request);

    @Mapping(target = "activeContracts", ignore = true)
    TenantResponse toResponse(Tenant tenant);

    List<TenantResponse> toResponseList(List<Tenant> tenants);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(TenantRequest request, @MappingTarget Tenant tenant);
}