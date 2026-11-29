package com.christ.clinics.service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.christ.clinics.domain.Appointment;
import com.christ.clinics.domain.AppointmentStatus;
import com.christ.clinics.domain.Doctor;
import com.christ.clinics.domain.Patient;
import com.christ.clinics.repository.AppointmentRepository;
import com.christ.clinics.repository.DoctorRepository;
import com.christ.clinics.repository.PatientRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Service 
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, PatientRepository patientRepository, DoctorRepository doctorRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    public String saveAppointment(Appointment appointment,String ssn,String doctorFirstName, String doctorLastName){
        Optional<Patient> getPatient =patientRepository.findBySsn(ssn);
        Optional<Doctor> getDoctor=doctorRepository.findByFirstNameAndLastName(doctorFirstName,doctorLastName);
        if(getPatient.isEmpty()){
             return "Patient not found with ssn: " + ssn;
    }
    if (getDoctor.isEmpty()) {
        return "Doctor not found: " + doctorFirstName + " " + doctorLastName;
    }

    Doctor doctor = getDoctor.get();
    // A4 — no double booking: doctor already booked on that date (status not CANCELLED)
    if (appointmentRepository.existsByDoctorAndAppointmentDateAndStatusNot(
            doctor, appointment.getAppointmentDate(), AppointmentStatus.CANCELLED)) {
        return "Doctor is already booked on that date";
    }

    appointment.setPatient(getPatient.get());
    appointment.setDoctor(doctor);
    appointmentRepository.save(appointment);
    return "Appointment saved successfully";
    }

    // A2
    public List<Appointment> findByStatus(AppointmentStatus status) {
        return appointmentRepository.findByStatusOrderByAppointmentDateAsc(status);
    }

    // A3
    public List<Appointment> findBetween(java.sql.Date start, java.sql.Date end) {
        return appointmentRepository.findByAppointmentDateBetweenOrderByAppointmentDateAsc(start, end);
    }

    public List<Appointment> getPendingAppointmentsForDoctor(UUID doctorId) {
    return appointmentRepository.findByDoctor_DoctorIdAndStatusOrderByAppointmentDateAsc(doctorId, AppointmentStatus.PENDING);
}

public List<Object[]> getPendingPastAppointments() {
    return appointmentRepository.findPendingPastAppointments();
}

public List<Object[]> getAppointmentCountPerDoctor() {
    return appointmentRepository.countAppointmentsPerDoctor();
}

public List<Appointment> getAppointmentsBySpecialization(String specializationName) {
    return appointmentRepository.findAppointmentsByDoctorSpecialization(specializationName);
}

public Page<Appointment> getDoctorAppointmentsPaginated(UUID doctorId, int page, int size) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("appointmentDate").ascending());
    return appointmentRepository.findByDoctor_DoctorId(doctorId, pageable);
}

    // C1
    public List<Object[]> countByStatus() {
        return appointmentRepository.countAppointmentsByStatus();
    }

    // C4
    @Transactional
    public String cancelDay(UUID doctorId, Date date) {
        int count = appointmentRepository.cancelAppointmentsForDoctorOnDate(doctorId, date);
        return count + " appointments cancelled";
    }

    // Bonus page
    public Page<Appointment> findAllPaged(Pageable pageable) {
        return appointmentRepository.findAll(pageable);
    }

    // Bonus delete
    @Transactional
    public String deleteCancelledBefore(Date date) {
        int count = appointmentRepository.deleteCancelledBefore(date);
        return count + " appointments deleted";
    }

     public List<Object[]> getDoctorWorkload(LocalDate start, LocalDate end) {
        return appointmentRepository.findDoctorWorkload(start, end);
    }

      public Object getDoctorAgenda(UUID doctorId, LocalDate date) {
        if (!doctorRepository.existsById(doctorId)) {
            return "The doctor with that id does not exist";
        }
        return appointmentRepository.findByDoctor_DoctorIdAndAppointmentDateAndStatusNotOrderByAppointmentDateAsc(
                doctorId, date, AppointmentStatus.CANCELLED);
    }


}
