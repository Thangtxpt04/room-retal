package com.txt.room_rental_management.mapper;

import com.txt.room_rental_management.dto.request.BuildingRequest;
import com.txt.room_rental_management.dto.response.BuildingResponse;
import com.txt.room_rental_management.entity.Building;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface BuildingMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "rooms", ignore = true)
    @Mapping(target = "financialSummaries", ignore = true)
    Building toEntity(BuildingRequest request);

    @Mapping(source = "createdBy.fullName", target = "createdByName")
    @Mapping(target = "totalRooms", ignore = true)
    @Mapping(target = "availableRooms", ignore = true)
    BuildingResponse toResponse(Building building);

    List<BuildingResponse> toResponseList(List<Building> buildings);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromRequest(BuildingRequest request, @MappingTarget Building building);
}
