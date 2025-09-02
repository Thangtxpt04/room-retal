package com.txt.room_rental_management.repository;

import com.txt.room_rental_management.entity.Contract;
import com.txt.room_rental_management.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ContractRepository extends JpaRepository<Contract, Long>, JpaSpecificationExecutor<Contract> {
    List<Contract> findByRoomId(Long roomId);
    List<Contract> findByTenantId(Long tenantId);
    List<Contract> findByStatus(Contract.ContractStatus status);

    @Query("SELECT c from Contract c where c.room.building.id = :buildingId")
    List<Contract> findByBuildingId(@Param("buildingId") Long buildingId);

    @Query("SELECT c from Contract c where c.endDate between :endDate AND :startDate")
    List<Contract> findByDate(@Param("endDate") LocalDate endDate, @Param("startDate") LocalDate startDate);

    Optional<Contract> findByContractCode(String contractCode);

    @Query("SELECT c from Contract c where c.room.id = :roomId and c.status = 'ACTIVE'")
    Optional<Contract> findActiveByRoomId(@Param("roomId") Long roomId);

    boolean existsByContractCode(String contractCode);

    // Xóa @Query và dùng method naming
    Optional<Contract> findByRoomIdAndStatus(Long roomId, Contract.ContractStatus status);

    // Hoặc nếu cần check cả room status
    Optional<Contract> findByRoomIdAndStatusAndRoomStatus(Long roomId, Contract.ContractStatus contractStatus, Room.RoomStatus roomStatus);
}
