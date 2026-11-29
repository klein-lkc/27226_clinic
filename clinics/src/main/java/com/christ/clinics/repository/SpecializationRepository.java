package com.christ.clinics.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.christ.clinics.domain.Specialization;

public interface SpecializationRepository extends JpaRepository<Specialization, UUID> {
    Optional<Specialization> findBySpecializationName(String specializationName);

    // B3 — JPQL: IS EMPTY
    @Query("SELECT s FROM Specialization s WHERE s.doctors IS EMPTY")
    List<Specialization> findUnusedSpecializations();
}
