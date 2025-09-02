package com.txt.room_rental_management.repository;

import com.txt.room_rental_management.entity.Building;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BuildingRepository extends JpaRepository<Building,Long> {
    Page<BuildingRepository> findByNameContainingIgnoreCase(String name, Pageable pageable);
    Page<BuildingRepository> findByAddressContainingIgnoreCase(String name, Pageable pageable);

    @Query("SELECT b FROM Building b where " +
            "(: name IS NULL OR LOWER(b.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:address IS NULL OR LOWER(b.address) LIKE LOWER(CONCAT('%', :address, '%')))")
    Page<Building> findByFilters(@Param("name") String name, @Param("address") String address, Pageable pageable);
}
