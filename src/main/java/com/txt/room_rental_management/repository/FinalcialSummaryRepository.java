package com.txt.room_rental_management.repository;

import com.txt.room_rental_management.entity.FinancialSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FinalcialSummaryRepository extends JpaRepository<FinancialSummary, Long> {
    Optional<FinancialSummary> findByMonthYearAndBuildingId(LocalDate monthYear, Long buildingId);
    List<FinancialSummary> findByBuildingIdOrderByMonthYearDesc(Long buildingId);
    List<FinancialSummary> findByMonthYear(LocalDate monthYear);

    @Query("SELECT f from FinancialSummary f where f.monthYear BETWEEN :startDate AND :endDate")
    List<FinancialSummary> findByMonthYearBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
