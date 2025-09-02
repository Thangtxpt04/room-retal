package com.txt.room_rental_management.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "rooms",
        uniqueConstraints = @UniqueConstraint(columnNames = {"building_id", "room_number"}),
        indexes = {
                @Index(name = "idx_building_room", columnList = "building_id, room_number"),
                @Index(name = "idx_building_status", columnList = "building_id, status")
        })
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "building_id", nullable = false)
    @JsonBackReference
    private Building building;

    @Column(name = "room_number", nullable = false, length = 50)
    @NotBlank(message = "Số phòng không được để trống")
    private String roomNumber;

    @Column(name = "floor_number")
    private Integer floorNumber;

    @Column(precision = 12, scale = 2)
    private BigDecimal price;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "text[]")
    @Convert(converter = StringListConverter.class)
    private List<String> images;

    @Enumerated(EnumType.ORDINAL)
    @Builder.Default
    private RoomStatus status = RoomStatus.AVAILABLE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;

    @Column(name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Relationships
    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Contract> contracts;

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum RoomStatus {
        AVAILABLE(1), OCCUPIED(2), MAINTENANCE(3);

        private final int value;

        RoomStatus(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }

        public static RoomStatus fromValue(int value) {
            for (RoomStatus status : RoomStatus.values()) {
                if (status.getValue() == value) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Invalid room status value: " + value);
        }
    }
}
