package com.christ.clinics.service;

import java.time.LocalDate;
import java.util.UUID;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import com.christ.clinics.repository.PrescriptionRepository;
import com.christ.clinics.repository.AppointmentRepository;
import com.christ.clinics.domain.Prescription;
import com.christ.clinics.domain.Appointment;
import com.christ.clinics.domain.AppointmentStatus;


@Service 
public class PrescriptionService {
    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository, AppointmentRepository appointmentRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public String savePrescription(UUID appointmentId, Prescription prescription) {
        if (appointmentId == null) {
            return "The appointment with that id does not exist";
        }
        Optional<Appointment> getAppointment = appointmentRepository.findById(appointmentId);
        if (getAppointment.isEmpty()) {
            return "The appointment with that id does not exist";
        }
        if (getAppointment.get().getStatus() != AppointmentStatus.COMPLETED) {
            return "Prescriptions are only for COMPLETED appointments";
        }
        prescription.setAppointment(getAppointment.get());
        prescription.setIssuedDate(LocalDate.now());
        prescriptionRepository.save(prescription);
        return "Prescription saved successfully";
    }

    // C2 — returns the list, or a String message when the appointment does not exist
    public Object findByAppointment(UUID appointmentId) {
        Optional<Appointment> getAppointment = appointmentRepository.findById(appointmentId);
        if (getAppointment.isEmpty()) {
            return "The appointment with that id does not exist";
        }
        return prescriptionRepository.findByAppointment(getAppointment.get());
    }

    // C3 — empty list when the patient has no prescription
    public List<Prescription> findByPatientSsn(String ssn) {
        return prescriptionRepository.findPrescriptionsByPatientSsn(ssn);
    }

    // C4 — update only medicineName, dosage and durationDays
    public String updatePrescription(UUID id, Prescription updatedPrescription) {
        Optional<Prescription> getPrescription = prescriptionRepository.findById(id);
        if (getPrescription.isEmpty()) {
            return "The prescription with that id does not exist";
        }
        Prescription prescription = getPrescription.get();
        prescription.setMedicineName(updatedPrescription.getMedicineName());
        prescription.setDosage(updatedPrescription.getDosage());
        prescription.setDurationDays(updatedPrescription.getDurationDays());
        prescriptionRepository.save(prescription);
        return "Prescription updated successfully";
    }

    // C4
    public String deletePrescription(UUID id) {
        Optional<Prescription> getPrescription = prescriptionRepository.findById(id);
        if (getPrescription.isEmpty()) {
            return "The prescription with that id does not exist";
        }
        prescriptionRepository.delete(getPrescription.get());
        return "Prescription deleted successfully";
    }

    // Bonus — rows of [medicineName, count]
    public List<Object[]> topMedicines() {
        return prescriptionRepository.findTopPrescribedMedicines();
    }
}
