package com.txt.room_rental_management.controller;

import com.txt.room_rental_management.dto.request.RoomRequest;
import com.txt.room_rental_management.dto.response.ApiResponse;
import com.txt.room_rental_management.dto.response.RoomResponse;
import com.txt.room_rental_management.service.RoomService;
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
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/rooms")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class RoomController {

    private final RoomService roomService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<RoomResponse>>> getAllRooms(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) String status) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<RoomResponse> rooms = roomService.getAllRooms(pageable, buildingId, status);

        return ResponseEntity.ok(ApiResponse.success(rooms));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RoomResponse>> getRoomById(@PathVariable Long id) {
        RoomResponse room = roomService.getRoomById(id);
        return ResponseEntity.ok(ApiResponse.success(room));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<RoomResponse>> createRoom(@Valid @RequestBody RoomRequest roomRequest) {
        RoomResponse room = roomService.createRoom(roomRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Tạo phòng thành công",room));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<RoomResponse>> updateRoom(@PathVariable Long id, @RequestBody RoomRequest roomRequest) {
        RoomResponse room = roomService.updateRoom(id, roomRequest);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật phòng thành công",room));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return ResponseEntity.ok(ApiResponse.success("Xoá phòng thành công", "Room deleted successfully"));
    }

    @PostMapping("/{id}/images")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<List<String>>> uploadRoomImages(
            @PathVariable Long id,
            @RequestParam("files") MultipartFile[] files) {
        List<String> imageUrls = roomService.uploadRoomImages(id, files);
        return ResponseEntity.ok(ApiResponse.success("Upload successfully",imageUrls));
    }

    @DeleteMapping("/{id}/images")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ApiResponse> deleteRoomImage(
            @PathVariable Long id,
            @RequestParam String imageUrl) {
        roomService.deleteRoomImages(id, imageUrl);
        return ResponseEntity.ok(ApiResponse.success("Delete successfully"));
    }

    @GetMapping("/avaiable")
    public ResponseEntity<ApiResponse<List<RoomResponse>>> getAvailableRooms(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) Long buildingId) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        List<RoomResponse> rooms = roomService.getAvailableRooms(buildingId, pageable);
        return ResponseEntity.ok(ApiResponse.success(rooms));
    }
}
