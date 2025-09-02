package com.txt.room_rental_management.service;

import com.txt.room_rental_management.exception.BadRequestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class FileUploadService {

    @Value("${file.upload.dir}")
    private String uploadDir;

    @Value("${file.upload.avatar-dir}")
    private String avatarDir;

    @Value("${file.upload.room-image-dir}")
    private String roomImageDir;

    private  static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png");

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

    public String uploadAvatar(MultipartFile file) {
        validateFile(file);
        return saveFile(file, avatarDir, "/uploads/avatars/");
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("File không được để trống");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException("File không vượt quá 5MB");
        }

        String originalFilename = file.getOriginalFilename();
        if(originalFilename == null) {
            throw new BadRequestException("Tên file không hợp lệ");
        }

        String extension = getFileExtension(originalFilename).toLowerCase();
        if(!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Chỉ chấp nhận file ảnh: " + String.join(", ",ALLOWED_EXTENSIONS));
        }

        String contentType = file.getContentType();
        if(contentType == null || !contentType.startsWith("image/")) {
            throw new BadRequestException("File phải là ảnh");
        }
    }

    private String saveFile(MultipartFile file, String directory, String urlPrefix) {
        try {
            // Tạo thư mục nếu chưa có
            Path uploadPath = Paths.get(directory);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Tạo tên file unique
            String originalFilename = file.getOriginalFilename();
            String extension = getFileExtension(originalFilename).toLowerCase();
            String fileName = UUID.randomUUID().toString() + "." + extension;

            // Lưu file
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath);

            String fileUrl = urlPrefix + fileName;
            return fileUrl;

        } catch (IOException e) {
            log.error("Error uploading file: {}", e.getMessage());
            throw new BadRequestException("Lỗi upload file " + e.getMessage());
        }
    }

    public void deleteFile(String fileUrl) {
        try {
            // Extract filename from URL
            String filename = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);

            // Determine directory based on URL
            String directory;
            if(fileUrl.startsWith("/uploads/avatars/")) {
                directory = avatarDir;
            }
            else if(fileUrl.startsWith("/uploads/rooms/")) {
                directory = roomImageDir;
            } else {
                throw new BadRequestException("URL file không hợp lệ");
            }

            Path filePath = Paths.get(directory, filename);
            Files.deleteIfExists(filePath);
            log.info("Deleted file successfully: {}", fileUrl);

        } catch (IOException e) {
            log.error("Error deleting file: {}", e.getMessage());
            throw new BadRequestException("Lỗi xoá file: "+ e.getMessage());
        }
    }

    public String getFileExtension(String filename) {
        if(filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }

    public void createDirectoriesIfNotExist(String directory) {
        try {
            Files.createDirectory(Paths.get(uploadDir));
            Files.createDirectory(Paths.get(avatarDir));
            Files.createDirectory(Paths.get(roomImageDir));
            log.info("Directory created successfully");

        } catch (IOException e) {
            log.error("Error creating directory: {}", e.getMessage());
        }
    }
}
