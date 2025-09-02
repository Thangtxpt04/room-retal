package com.txt.room_rental_management.repository;

import com.txt.room_rental_management.entity.Tenant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, Long> {
    Optional<Tenant> findByIdCard(String idCard);
    Optional<Tenant> findByPhoneNumber(String userName);

    boolean existsByIdCard(String idCard);
    boolean existsByPhoneNumber(String phoneNumber);

    Page<Tenant> findByFullNameContainingIgnoreCase(String fullName, Pageable pageable);
    Page<Tenant> findByPhoneNumberContainingIgnoreCase(String phoneNumber, Pageable pageable);

    @Query("SELECT t from Tenant t where " +
            "(:fullName IS NULL or LOWER(t.fullName) LIKE LOWER(CONCAT('%', :fullName, '%'))) AND " +
            "(:phoneNumber IS NULL OR t.phoneNumber LIKE CONCAT('%', :phoneNumber, '%'))")
    Page<Tenant> findByFilter(@Param("fullName") String fullName, @Param("phoneNumber") String phoneNumber, Pageable pageable);

    List<Tenant> findByFullNameContainingIgnoreCaseOrPhoneNumberContaining(String fullName, String phoneNumber);
}
