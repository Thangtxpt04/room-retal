package com.txt.room_rental_management.mapper;

import com.txt.room_rental_management.dto.request.RoomRequest;
import com.txt.room_rental_management.dto.response.RoomResponse;
import com.txt.room_rental_management.entity.Room;
import org.mapstruct.*;

import java.math.BigDecimal;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RoomMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "building", ignore = true)
    @Mapping(target = "price", source = "price", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "status", source = "status", qualifiedByName = "intToRoomStatus")
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "contracts", ignore = true)
    Room toEntity(RoomRequest request);

    @Mapping(source = "building.id", target = "buildingId")
    @Mapping(source = "building.name", target = "buildingName")
    @Mapping(source = "status", target = "status", qualifiedByName = "roomStatusToString")
    @Mapping(source = "createdBy.fullName", target = "createdByName")
    @Mapping(target = "activeContract", ignore = true)
    RoomResponse toResponse(Room room);

    List<RoomResponse> toResponseList(List<Room> rooms);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "building", ignore = true)
    @Mapping(target = "price", source = "price", qualifiedByName = "doubleToDecimal")
    @Mapping(target = "status", source = "status", qualifiedByName = "intToRoomStatus")
    void updateEntityFromRequest(RoomRequest request, @MappingTarget Room room);

    @Named("doubleToDecimal")
    default BigDecimal doubleToDecimal(Double value) {
        return value != null ?  BigDecimal.valueOf(value) : null;
    }

    @Named("intToRoomStatus")
    default Room.RoomStatus intToRoomStatus(Integer status) {
        return status != null ? Room.RoomStatus.fromValue(status) : Room.RoomStatus.AVAILABLE;
    }

    @Named("roomStatusToString")
    default String roomStatusToString(Room.RoomStatus status) {
        return status != null ? status.name() : null;
    }
}
