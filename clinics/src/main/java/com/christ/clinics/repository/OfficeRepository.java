package com.christ.clinics.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.christ.clinics.domain.Office;

public interface OfficeRepository extends JpaRepository<Office, UUID> {
    Optional<Office> findByOfficeName(String officeName);
    Optional<Office> findByOfficeNumber(int officeNumber);

    // C3 — JPQL: 3-way JOIN, ORDER BY COUNT DESC (top row via Pageable)
    @Query("SELECT o.officeName, o.officeNumber, COUNT(a) " +
           "FROM Appointment a JOIN a.doctor d JOIN d.office o " +
           "GROUP BY o.officeName, o.officeNumber " +
           "ORDER BY COUNT(a) DESC")
    List<Object[]> findBusiestOffice(Pageable pageable);

    @Query("SELECT o FROM Office o WHERE NOT EXISTS (SELECT d FROM Doctor d WHERE d.office = o) "
         + "ORDER BY o.officeNumber ASC")
    List<Office> findFreeOffices();
}
