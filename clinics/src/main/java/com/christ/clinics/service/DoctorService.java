package com.christ.clinics.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.christ.clinics.domain.Doctor;
import com.christ.clinics.domain.Office;
import com.christ.clinics.domain.Specialization;
import com.christ.clinics.repository.DoctorRepository;
import com.christ.clinics.repository.OfficeRepository;
import com.christ.clinics.repository.SpecializationRepository;

import jakarta.transaction.Transactional;


@Service
public class DoctorService {
    
    @Autowired 
    private DoctorRepository doctorRepository;
    @Autowired
    private OfficeRepository officeRepository;
    @Autowired
    private SpecializationRepository specializationRepository;

    // Add a method to save a doctor
    public Doctor saveDoctor(Doctor doctor){
        return doctorRepository.save(doctor);
    }
    
    public List<Doctor> getAllDoctors() { // Add a method to get all doctors
        return doctorRepository.findAll();
    }

    public Doctor getDoctorById(UUID doctorId) { // Add a method to get a doctor by ID
        Optional<Doctor> doctor = doctorRepository.findById(doctorId);
        if (doctor.isPresent()) {
            return doctor.get();
        } else {
            throw new RuntimeException("Doctor not found with id: " + doctorId);
        }
    }

    public void deleteDoctor(UUID doctorId) { // Add a method to delete a doctor by ID
        doctorRepository.deleteById(doctorId);
    }

    public Doctor updateDoctor(UUID doctorId, Doctor updatedDoctor) { // Add a method to update a doctor by ID
        Optional<Doctor> existingDoctor = doctorRepository.findById(doctorId);
        if (existingDoctor.isPresent()) {
            Doctor doctor = existingDoctor.get();
            doctor.setFirstName(updatedDoctor.getFirstName());
            doctor.setLastName(updatedDoctor.getLastName());
            doctor.setDateOfBirth(updatedDoctor.getDateOfBirth());
            return doctorRepository.save(doctor);
        } else {
            System.out.println("Doctor not found with id: " + doctorId);
            return null;
        }
    }

    // check if officeId  is not atken by another doctor
   public String savecDoctor2(Doctor doctor,int officeNumber){
    // You can add logic here to check if the officeId is already taken by another doctor
    Optional<Office> getoffice = officeRepository.findByOfficeNumber(officeNumber);
    // Check office if it is not taken by other doctor.
    if(getoffice.isPresent()){
        Boolean checkIfOfficeTaken = doctorRepository.existsByOffice(getoffice.get());
        if(!checkIfOfficeTaken){
            doctor.setOffice(getoffice.get());
            doctorRepository.save(doctor);
            return "Doctor saved successfully";
        }else{
            return "Office is already taken by another doctor";
        }
    }else{
        return "Office with that number does not exist ";
    }

   }
//////
    

///

    // B1
    public List<Doctor> findBySpecialization(String name) {
        return doctorRepository.findBySpecializationNameIgnoreCase(name);
    }

    // B2
    public List<Doctor> findDoctorsWithoutOffice() {
        return doctorRepository.findDoctorsWithoutOffice();
    }
    
     public List<Doctor> searchByName(String name) {
        return doctorRepository.searchByName(name);
    }

    @Transactional
    public String removeSpecializationFromDoctor(UUID doctorId, UUID specializationId) {
        Optional<Doctor> getDoctor = doctorRepository.findById(doctorId);
        if (getDoctor.isEmpty()) {
            return "The doctor with that id does not exist";
        }
        Optional<Specialization> getSpecialization = specializationRepository.findById(specializationId);
        if (getSpecialization.isEmpty()) {
            return "That specialization does not exist";
        }
        Doctor doctor = getDoctor.get();
        if (!doctor.getSpecializations().contains(getSpecialization.get())) {
            return "The doctor does not have that specialization";
        }
        doctor.getSpecializations().remove(getSpecialization.get());
        doctorRepository.save(doctor);
        return "Specialization removed from the doctor";
    }

    @Transactional
    public String changeOffice(UUID doctorId, int officeNumber) {
        Optional<Doctor> getDoctor = doctorRepository.findById(doctorId);
        if (getDoctor.isEmpty()) {
            return "The doctor with that id does not exist";
        }
        Optional<Office> getOffice = officeRepository.findByOfficeNumber(officeNumber);
        if (getOffice.isEmpty()) {
            return "The office with that office number does not exist";
        }
        if (doctorRepository.existsByOfficeAndDoctorIdNot(getOffice.get(), doctorId)) {
            return "That office is taken by other doctor";
        }
        Doctor doctor = getDoctor.get();
        doctor.setOffice(getOffice.get());
        doctorRepository.save(doctor);
        return "Office changed successfully";
    }

    @Transactional
    public String addSpecializationToDoctor(UUID doctorId, UUID specializationId) {
        Optional<Doctor> getDoctor = doctorRepository.findById(doctorId);
        if (getDoctor.isEmpty()) {
            return "The doctor with that id does not exist";
        }
        Optional<Specialization> getSpecialization = specializationRepository.findById(specializationId);
        if (getSpecialization.isEmpty()) {
            return "That specialization does not exist";
        }
        Doctor doctor = getDoctor.get();
        if (doctor.getSpecializations().contains(getSpecialization.get())) {
            return "The doctor already has that specialization";
        }
        doctor.getSpecializations().add(getSpecialization.get());
        doctorRepository.save(doctor);
        return "Specialization added to the doctor";
    }
}
