package com.christ.clinics.service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.christ.clinics.domain.AppointmentStatus;
import com.christ.clinics.repository.AppointmentRepository;
import com.christ.clinics.repository.DoctorRepository;
import com.christ.clinics.repository.OfficeRepository;
import com.christ.clinics.repository.PatientRepository;
import com.christ.clinics.repository.PrescriptionRepository;

@Service 
public class DashboardService {
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final DoctorRepository doctorRepository;
    private final OfficeRepository officeRepository;

    public DashboardService(PatientRepository patientRepository, AppointmentRepository appointmentRepository,
            PrescriptionRepository prescriptionRepository, DoctorRepository doctorRepository,
            OfficeRepository officeRepository) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.doctorRepository = doctorRepository;
        this.officeRepository = officeRepository;
    }

    // we are going to use linkedHashmap to store the data in the order we want to display it on the dashboard
    public Map<String, Long> getSummary(){
        Map<String, Long> summary = new LinkedHashMap<>();
        summary.put("Patients", patientRepository.count());
        summary.put("Doctors", doctorRepository.count());
        summary.put("freeOffices", (long) officeRepository.findFreeOffices().size());
        summary.put("appointmentsToday", appointmentRepository.countByAppointmentDate(LocalDate.now()));
        summary.put("scheduled", appointmentRepository.countByStatus(AppointmentStatus.SCHEDULED));
        summary.put("prescriptions", prescriptionRepository.count());
        return summary;
    }
}
