package com.txt.room_rental_management.controller;

import com.txt.room_rental_management.dto.request.BuildingRequest;
import com.txt.room_rental_management.dto.response.ApiResponse;
import com.txt.room_rental_management.dto.response.BuildingResponse;
import com.txt.room_rental_management.dto.response.RoomResponse;
import com.txt.room_rental_management.service.BuildingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/buildings")
@RequiredArgsConstructor
public class BuildingController {
    private final BuildingService buildingService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<BuildingResponse>>> getAllBuildings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String address) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<BuildingResponse> buildings = buildingService.getAllBuildings(pageable, name, address);

        return ResponseEntity.ok(ApiResponse.success(buildings));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BuildingResponse>> getBuildingById(@PathVariable Long id) {
        BuildingResponse building = buildingService.getBuildingById(id);
        return ResponseEntity.ok(ApiResponse.success(building));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<BuildingResponse>> createBuilding(@Valid @RequestBody BuildingRequest request) {
        BuildingResponse building = buildingService.createBuilding(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Tao toa nha thanh cong", building));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<BuildingResponse>> updateBuilding(@PathVariable Long id, @Valid @RequestBody BuildingRequest request) {
        BuildingResponse building = buildingService.updateBuilding(id, request);
        return ResponseEntity.ok(ApiResponse.success("Cap nhat toa nha thanh cong",building));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteBuildingRooms(@PathVariable Long id) {
        buildingService.deleteBuilding(id);
        return ResponseEntity.ok(ApiResponse.success("Xoa toa nha thanh cong", "Building deleted successfully"));
    }

    @GetMapping("{id}/rooms")
    public ResponseEntity<ApiResponse<Page<RoomResponse>>> getBuildingRooms(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "roomNumber") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<RoomResponse> rooms = buildingService.getBuildingRooms(id, pageable);
        return ResponseEntity.ok(ApiResponse.success(rooms));
    }
}
