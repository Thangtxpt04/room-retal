package com.txt.room_rental_management.service;

import com.txt.room_rental_management.dto.request.BuildingRequest;
import com.txt.room_rental_management.dto.response.BuildingResponse;
import com.txt.room_rental_management.dto.response.RoomResponse;
import com.txt.room_rental_management.entity.Building;
import com.txt.room_rental_management.entity.Room;
import com.txt.room_rental_management.entity.User;
import com.txt.room_rental_management.exception.BadRequestException;
import com.txt.room_rental_management.exception.ResourceNotFoundException;
import com.txt.room_rental_management.mapper.BuildingMapper;
import com.txt.room_rental_management.mapper.RoomMapper;
import com.txt.room_rental_management.repository.BuildingRepository;
import com.txt.room_rental_management.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class BuildingService {

    private final BuildingRepository buildingRepository;
    private final RoomRepository roomRepository;
    private final BuildingMapper buildingMapper;
    private final RoomMapper roomMapper;

    public Page<BuildingResponse> getAllBuildings(Pageable pageable, String name, String address) {
        Page<Building> buildings = (name != null || address != null)
                ? buildingRepository.findByFilters(name, address, pageable)
                : buildingRepository.findAll(pageable);
        return buildings.map(this::mapToBuildingResponse);
    }

    public BuildingResponse getBuildingById(Long id) {
        Building building = findBuildingById(id);
        return mapToBuildingResponse(building);
    }

    @Transactional
    public BuildingResponse createBuilding(BuildingRequest request) {
        User currentUser = getCurrentUser();
        Building building = buildingMapper.toEntity(request);
        building.setCreatedBy(currentUser);
        building.setUpdatedBy(currentUser);
        Building savedBuilding = buildingRepository.save(building);
        log.info("Building created: {} by user: {}", savedBuilding.getName(), currentUser.getUsername());
        return mapToBuildingResponse(savedBuilding);
    }

    @Transactional
    public BuildingResponse updateBuilding(Long id, BuildingRequest request) {
        Building building = findBuildingById(id);
        User currentUser = getCurrentUser();
        buildingMapper.updateEntityFromRequest(request, building);
        building.setUpdatedBy(currentUser);
        Building updatedBuilding = buildingRepository.save(building);
        log.info("Building updated: {} by user: {}", updatedBuilding.getName(), currentUser.getUsername());
        return mapToBuildingResponse(updatedBuilding);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteBuilding(Long id) {
        Building building = findBuildingById(id);
        long roomCount = roomRepository.countByBuildingId(id);
        if (roomCount > 0) {
            throw new BadRequestException("Không thể xóa tòa nhà có phòng. Vui lòng xóa tất cả phòng trước.");
        }
        buildingRepository.delete(building);
        log.info("Building deleted: {}", building.getName());
    }

    public Page<RoomResponse> getBuildingRooms(Long buildingId, Pageable pageable) {
        findBuildingById(buildingId);
        Page<Room> rooms = roomRepository.findByBuildingId(buildingId, pageable);
        return rooms.map(roomMapper::toResponse);
    }

    private Building findBuildingById(Long id) {
        return buildingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Building", "id", id));
    }

    private BuildingResponse mapToBuildingResponse(Building building) {
        BuildingResponse response = buildingMapper.toResponse(building);
        long totalRooms = roomRepository.countByBuildingId(building.getId());
        long occupiedRooms = roomRepository.countByBuildingIdAndStatus(building.getId(), Room.RoomStatus.OCCUPIED);
        long availableRooms = roomRepository.countByBuildingIdAndStatus(building.getId(), Room.RoomStatus.AVAILABLE);
        if (totalRooms > Integer.MAX_VALUE || occupiedRooms > Integer.MAX_VALUE || availableRooms > Integer.MAX_VALUE) {
            throw new IllegalStateException("Số lượng phòng vượt quá giới hạn");
        }
        response.setTotalRooms((int) totalRooms);
        response.setOccupiedRooms((int) occupiedRooms);
        response.setAvailableRooms((int) availableRooms);
        return response;
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}