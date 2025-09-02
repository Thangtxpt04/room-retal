package com.txt.room_rental_management.service;

import com.txt.room_rental_management.dto.request.RoomRequest;
import com.txt.room_rental_management.dto.response.RoomResponse;
import com.txt.room_rental_management.entity.Building;
import com.txt.room_rental_management.entity.Contract;
import com.txt.room_rental_management.entity.Room;
import com.txt.room_rental_management.entity.User;
import com.txt.room_rental_management.exception.BadRequestException;
import com.txt.room_rental_management.exception.ResourceNotFoundException;
import com.txt.room_rental_management.mapper.RoomMapper;
import com.txt.room_rental_management.repository.BuildingRepository;
import com.txt.room_rental_management.repository.ContractRepository;
import com.txt.room_rental_management.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomService {
    private final RoomRepository roomRepository;
    private final BuildingRepository buildingRepository;
    private final ContractRepository contractRepository;
    private final RoomMapper roomMapper;

    @Value("${file.upload.room-image-dir}")
    private String roomImageDir;

    public Page<RoomResponse> getAllRooms(Pageable pageable, Long buildingId, String status) {
        Page<Room> rooms;

        if(buildingId != null && status != null) {
            Room.RoomStatus roomStatus = Room.RoomStatus.valueOf(status.toUpperCase());
            rooms = roomRepository.findByBuildingIdAndStatus(buildingId, roomStatus, pageable);
        } else if (buildingId != null) {
            rooms = roomRepository.findByBuildingId(buildingId, pageable);
        } else {
            rooms = roomRepository.findAll(pageable);
        }

        return rooms.map(this::mapToRoomResponse);
    }

    public RoomResponse getRoomById(Long id) {
        Room room = findRoomById(id);
        return mapToRoomResponse(room);
    }

    @Transactional
    public RoomResponse createRoom(RoomRequest request) {
        User currentUser = getCurrentUser();
        Building building = findBuildingById(request.getBuildingId());

        if(roomRepository.existsByBuildingIdAndRoomNumber(request.getBuildingId(), request.getRoomNumber())) {
            throw new BadRequestException("Số phòng đã tồn tại trong toà nhà này");
        }

        Room room = roomMapper.toEntity(request);
        room.setBuilding(building);
        room.setCreatedBy(currentUser);
        room.setUpdatedBy(currentUser);
        Room savedRoom = roomRepository.save(room);
        log.info("Room created: {} in building: {} by user: {}", savedRoom.getRoomNumber(), building.getName(), currentUser.getUsername());
        return mapToRoomResponse(savedRoom);
    }

    @Transactional
    public RoomResponse updateRoom(Long id, RoomRequest request) {
        Room room = findRoomById(id);
        User currentUser = getCurrentUser();

        // Check if room number is being changed and already exists
        if(!room.getRoomNumber().equals(request.getRoomNumber()) && roomRepository.existsByBuildingIdAndRoomNumber(request.getBuildingId(), request.getRoomNumber())) {
            throw new BadRequestException("Số phòng đã tồn tại trong toà nhà này");
        }

        roomMapper.updateEntityFromRequest(request, room);
        room.setUpdatedBy(currentUser);

        Room savedRoom = roomRepository.save(room);
        log.info("Room updated: {} by user: {}", savedRoom.getRoomNumber(), currentUser.getUsername());
        return mapToRoomResponse(savedRoom);
    }

    @Transactional
    public void deleteRoom(Long id) {
        Room room = findRoomById(id);

        // Check if room has active contracts
        List<Contract> activeContracts = contractRepository.findByRoomId(id).stream()
                .filter(contract -> contract.getStatus() == Contract.ContractStatus.ACTIVE)
                .collect(Collectors.toList());

        if(!activeContracts.isEmpty()) {
            throw new BadRequestException("Không thể xoá phòng có hợp đồng đang hoạt động");
        }

        // Delete room images from filesystem
        if(room.getImages() != null && room.getImages().size() > 0) {
            room.getImages().forEach(this::deleteImageFile);
        }

        roomRepository.delete(room);
        log.info("Room deleted: {}", room.getRoomNumber());
    }

    @Transactional
    public List<String> uploadRoomImages(Long roomId, MultipartFile[] files) {
        Room room = findRoomById(roomId);
        List<String> imagesUrls = new ArrayList<>();

        // Create directory if not exists
        try {
            Path uploadPath = Paths.get(roomImageDir);
            if(!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            for (MultipartFile file : files) {
                if(!file.isEmpty()) {
                    // Validate file type
                    String contentType = file.getContentType();
                    if(contentType == null || !contentType.startsWith("image/")) {
                        throw new BadRequestException("Chỉ chấp nhận file ảnh");
                    }

                    // Generate unique filename
                    String originalFilename = file.getOriginalFilename();
                    String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                    String fileName = UUID.randomUUID().toString() + extension;

                    // Save file
                    Path filePath = uploadPath.resolve(fileName);
                    Files.copy(file.getInputStream(), filePath);

                    String imageUrl = "/uploads/rooms/" + fileName;
                    imagesUrls.add(imageUrl);
                }
            }

            // Add to room's image list
            List<String> currentImages = room.getImages() != null ? new ArrayList<>(room.getImages()) : new ArrayList<>();
            currentImages.addAll(imagesUrls);
            room.setImages(currentImages);
            roomRepository.save(room);
            log.info("Room images uploaded: {}", imagesUrls.size(), room.getRoomNumber());
        } catch (IOException e) {
            log.error("Error uploading images", e);
        }

        return imagesUrls;
    }

    @Transactional
    public void deleteRoomImages(Long roomId, String imageUrl) {
        Room room = findRoomById(roomId);
        if(room.getImages() != null && room.getImages().contains(imageUrl)) {
            List<String> uploadedImages = new ArrayList<>(room.getImages());
            uploadedImages.remove(imageUrl);
            room.setImages(uploadedImages);

            roomRepository.save(room);
            deleteImageFile(imageUrl);
            log.info("Room images deleted {} for room: {}", imageUrl, room.getRoomNumber());
        } else {
            throw new BadRequestException("Ảnh không tồn tại");
        }
    }

    private Room findRoomById(Long roomId) {
        return roomRepository.findById(roomId).orElseThrow(() -> new ResourceNotFoundException("room", "id", roomId));
    }

    private Building findBuildingById(Long id) {
        return buildingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Building", "id", id));
    }

    private RoomResponse    mapToRoomResponse(Room room) {
        RoomResponse roomResponse = roomMapper.toResponse(room);

        return roomResponse;
    }

    public void deleteImageFile(String imageUrl) {
        try {
            String fileName = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
            Path path = Paths.get(roomImageDir + fileName);
            Files.deleteIfExists(path);
        } catch (IOException e) {
            log.error("Error deleting image file: {}", imageUrl, e);
        }
    }

    public List<RoomResponse> getAvailableRooms(Long buildingId, Pageable pageable) {
        Page<Room> rooms;
        if(buildingId != null) {
            rooms = roomRepository.findByBuildingIdAndStatus(buildingId, Room.RoomStatus.AVAILABLE, pageable);
        } else {
            rooms = roomRepository.findByStatus(Room.RoomStatus.AVAILABLE, pageable);
        }

        return rooms.stream()
                .map(this::mapToRoomResponse)
                .collect(Collectors.toList());
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
