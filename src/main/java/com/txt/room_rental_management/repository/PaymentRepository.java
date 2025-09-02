package com.txt.room_rental_management.repository;

import com.txt.room_rental_management.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long>, JpaSpecificationExecutor<Payment> {
    List<Payment> findByContractId(Long contractId);
    List<Payment> findByStatus(Payment.PaymentStatus status);

    @Query("SELECT p FROM Payment p WHERE p.contract.room.building.id = :buildingId")
    List<Payment> findByBuildingId(@Param("buildingId") Long buildingId);

    @Query("SELECT p FROM Payment p WHERE p.paymentMonth BETWEEN :startDate AND :endDate")
    List<Payment> findByPaymentMonthBetween(@Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate);

    @Query("SELECT p FROM Payment p WHERE p.contract.id = :contractId AND p.paymentMonth = :paymentMonth")
    Optional<Payment> findByContractIdAndPaymentMonth(@Param("contractId") Long contractId,
                                                      @Param("paymentMonth") LocalDate paymentMonth);

    Optional<Payment> findByPaymentCode(String paymentCode);
    boolean existsByPaymentCode(String paymentCode);

    List<Payment> findByStatusInAndPaymentMonthBefore(List<Payment.PaymentStatus> statuses, LocalDate currentDate);

    List<Payment> findByStatusAndPaymentMonthBefore(Payment.PaymentStatus status, LocalDate currentDate);

}