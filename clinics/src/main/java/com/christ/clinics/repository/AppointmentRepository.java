package com.christ.clinics.repository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.christ.clinics.domain.Appointment;
import com.christ.clinics.domain.AppointmentStatus;
import com.christ.clinics.domain.Doctor;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    List<Appointment> findByReasonContainingIgnoreCaseOrderByAppointmentDateAsc(String keyword);

    // 1. Derived query : tous les rendez-vous PENDING d'un docteur, triés par date croissante
    List<Appointment> findByDoctor_DoctorIdAndStatusOrderByAppointmentDateAsc(UUID doctorId, AppointmentStatus status);

    // A2 — DERIVED: enum parameter + OrderBy
    List<Appointment> findByStatusOrderByAppointmentDateAsc(AppointmentStatus status);

    // A3 — DERIVED: Between
    List<Appointment> findByAppointmentDateBetweenOrderByAppointmentDateAsc(Date start, Date end);

    // A4 — DERIVED: existsBy + And + Not
    boolean existsByDoctorAndAppointmentDateAndStatusNot(Doctor doctor, Date appointmentDate, AppointmentStatus status);

    // 2. JPQL : rendez-vous PENDING dont la date est déjà passée, sans DTO (Object[] à la place)
    @Query("SELECT p.firstName, p.lastName, d.firstName, d.lastName, a.appointmentDate " +
           "FROM Appointment a JOIN a.patient p JOIN a.doctor d " +
           "WHERE a.status = com.christ.clinics.domain.AppointmentStatus.PENDING " +
           "AND a.appointmentDate < CURRENT_DATE")
    List<Object[]> findPendingPastAppointments();

    // 3. Aggregate : nombre de rendez-vous par docteur, triés du plus occupé au moins occupé
    @Query("SELECT a.doctor.doctorId, a.doctor.firstName, a.doctor.lastName, COUNT(a) " +
           "FROM Appointment a " +
           "GROUP BY a.doctor.doctorId, a.doctor.firstName, a.doctor.lastName " +
           "ORDER BY COUNT(a) DESC")
    List<Object[]> countAppointmentsPerDoctor();

    // 4. JOIN sur 2 relations : rendez-vous des docteurs ayant une spécialisation donnée
    @Query("SELECT a FROM Appointment a " +
           "JOIN a.doctor d " +
           "JOIN d.specializations s " +
           "WHERE s.specializationName = :specializationName")
    List<Appointment> findAppointmentsByDoctorSpecialization(@Param("specializationName") String specializationName);

    // 5. Pagination : rendez-vous d'un docteur, triés par date
    Page<Appointment> findByDoctor_DoctorId(UUID doctorId, Pageable pageable);

    // C1 — JPQL: GROUP BY + COUNT
    @Query("SELECT a.status, COUNT(a) FROM Appointment a GROUP BY a.status")
    List<Object[]> countAppointmentsByStatus();

    // C4 — JPQL: UPDATE + @Modifying
    @Modifying
    @Query("UPDATE Appointment a SET a.status = com.christ.clinics.domain.AppointmentStatus.CANCELLED " +
           "WHERE a.doctor.doctorId = :doctorId AND a.appointmentDate = :date " +
           "AND a.status <> com.christ.clinics.domain.AppointmentStatus.COMPLETED")
    int cancelAppointmentsForDoctorOnDate(@Param("doctorId") UUID doctorId, @Param("date") Date date);

    // Bonus — JPQL DELETE
    @Modifying
    @Query("DELETE FROM Appointment a WHERE a.status = com.christ.clinics.domain.AppointmentStatus.CANCELLED " +
           "AND a.appointmentDate < :date")
    int deleteCancelledBefore(@Param("date") Date date);

   // number of appointments of one day
    long countByAppointmentDate(LocalDate appointmentDate);

   // number of appointments of one status)
    long countByStatus(AppointmentStatus status);

     @Query("SELECT d.firstName, d.lastName, COUNT(a) FROM Appointment a JOIN a.doctor d " +
           "WHERE a.status = com.christ.clinics.domain.AppointmentStatus.COMPLETED " +
           "AND a.appointmentDate BETWEEN :start AND :end " +
           "GROUP BY d.firstName, d.lastName ORDER BY COUNT(a) DESC")
    List<Object[]> findDoctorWorkload(@Param("start") LocalDate start, @Param("end") LocalDate end);

    // D1 — DERIVED: And + StatusNot (agenda of a doctor for one day, without CANCELLED)
    List<Appointment> findByDoctor_DoctorIdAndAppointmentDateAndStatusNotOrderByAppointmentDateAsc(
            UUID doctorId, LocalDate appointmentDate, AppointmentStatus status);

}
