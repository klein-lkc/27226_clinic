package com.christ.clinics.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.christ.clinics.repository.DoctorRepository;
import com.christ.clinics.repository.PatientRepository;
import com.christ.clinics.domain.Patient;
@Service 
public class PatientService {
    
    @Autowired 
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;
    
    public Patient save(Patient patient) {
        return patientRepository.save(patient);
    }

    public List<Patient> getAllPatients(){
        return patientRepository.findAll();  
    }

  public Patient getPatientById(UUID patientId) {
    Optional<Patient> patient = patientRepository.findById(patientId);
    if (patient.isPresent()) {
        return patient.get();
    } else {
        throw new RuntimeException("Patient not found with id: " + patientId);
    }
}

    public void deletePatientById(java.util.UUID patientId){
        patientRepository.deleteById(patientId);
    }

    public Patient updatePatient(UUID patientId , Patient updatedPatient){
        Optional<Patient> existingPatient = patientRepository.findById(patientId);
        if(existingPatient.isPresent()){
            Patient patient = existingPatient.get();
            patient.setFirstName(updatedPatient.getFirstName());
            patient.setLastName(updatedPatient.getLastName());
            patient.setDateOfBirth(updatedPatient.getDateOfBirth());
            return patientRepository.save(patient);
        }
        else{
            throw new RuntimeException("Patient not found with id: " + patientId);
        }
    }

    // A1
    public List<Patient> findByLastName(String lastName) {
        return patientRepository.findByLastNameIgnoreCaseOrderByFirstNameAsc(lastName);
    }

    // B4 — returns list of patients, or a String message if doctor does not exist
    public Object findPatientsOfDoctor(UUID doctorId) {
        if (!doctorRepository.existsById(doctorId)) {
            return "The doctor with that id does not exist";
        }
        return patientRepository.findDistinctPatientsByDoctorId(doctorId);
    }

    // C2
    public List<Patient> findFrequentPatients(long min) {
        return patientRepository.findFrequentPatients(min);
    }
}
