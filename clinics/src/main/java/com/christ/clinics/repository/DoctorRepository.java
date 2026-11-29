package com.christ.clinics.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.christ.clinics.domain.Doctor;
import com.christ.clinics.domain.Office;

public interface DoctorRepository extends JpaRepository<Doctor, UUID> {
    boolean existsByOffice(Office office);
    boolean existsByOfficeAndDoctorIdNot(Office office, UUID doctorId);

    Optional<Doctor> findByFirstNameAndLastName(String firstName, String lastName);

    // B1 — JPQL: JOIN on collection + LOWER
    @Query("SELECT d FROM Doctor d JOIN d.specializations s WHERE LOWER(s.specializationName) = LOWER(:name)")
    List<Doctor> findBySpecializationNameIgnoreCase(@Param("name") String name);

    // B2 — JPQL: IS NULL
    @Query("SELECT d FROM Doctor d WHERE d.office IS NULL ORDER BY d.lastName ASC")
    List<Doctor> findDoctorsWithoutOffice();

    @Query("SELECT d FROM Doctor d WHERE LOWER(d.firstName) LIKE LOWER(CONCAT('%', :name, '%')) "
         + "OR LOWER(d.lastName) LIKE LOWER(CONCAT('%', :name, '%')) ORDER BY d.lastName ASC")
    List<Doctor> searchByName(@Param("name") String name);
}
