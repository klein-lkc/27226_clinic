package com.christ.clinics.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.christ.clinics.domain.Prescription;
import com.christ.clinics.domain.Appointment;

public interface PrescriptionRepository extends JpaRepository<Prescription, UUID> {
    List<Prescription> findByAppointment(Appointment appointment);; // find prescriptions by appointment ID
    @Query("SELECT p FROM Prescription p WHERE p.appointment.patient.ssn = :ssn ORDER BY p.issuedDate DESC")
    List<Prescription> findPrescriptionsByPatientSsn(@Param("ssn") String ssn);
    boolean existsByAppointment_AppointmentId(UUID appointmentId);
    @Query("SELECT p.medicineName, COUNT(p) FROM Prescription p GROUP BY p.medicineName ORDER BY COUNT(p) DESC")
    List<Object[]> findTopPrescribedMedicines();

    
}
