package com.christ.clinics.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.christ.clinics.domain.Doctor;
import com.christ.clinics.service.DoctorService;

// @RestController 
@RequestMapping ("/api/doctors")
public class DoctorController {
    
    @Autowired
    private DoctorService DoctorService;

    @PostMapping("/save")
    public ResponseEntity<Doctor> saveDoctor(@RequestBody Doctor doctor) {
        Doctor saved = DoctorService.saveDoctor(doctor);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        return new ResponseEntity<>(DoctorService.getAllDoctors(), HttpStatus.OK);
    }

    // B1
    @GetMapping("/by-specialization")
    public ResponseEntity<List<Doctor>> findBySpecialization(@RequestParam String name) {
        return new ResponseEntity<>(DoctorService.findBySpecialization(name), HttpStatus.OK);
    }

    // B2
    @GetMapping("/without-office")
    public ResponseEntity<List<Doctor>> findDoctorsWithoutOffice() {
        return new ResponseEntity<>(DoctorService.findDoctorsWithoutOffice(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Doctor> getDoctorById(@PathVariable UUID id) {
        return new ResponseEntity<>(DoctorService.getDoctorById(id), HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Doctor> updateDoctor(@PathVariable UUID id, @RequestBody Doctor doctor) {
        Doctor updated = DoctorService.updateDoctor(id, doctor);
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDoctor(@PathVariable UUID id) {
        DoctorService.deleteDoctor(id);
        return new ResponseEntity<>("Doctor deleted successfully", HttpStatus.OK);
    }

    @PostMapping("/{doctorId}/specializations/{specializationId}")
public ResponseEntity<String> addSpecialization(@PathVariable UUID doctorId, @PathVariable UUID specializationId) {
    return new ResponseEntity<>(DoctorService.addSpecializationToDoctor(doctorId, specializationId), HttpStatus.OK);
}

@DeleteMapping("/{doctorId}/specializations/{specializationId}")
public ResponseEntity<String> removeSpecialization(@PathVariable UUID doctorId, @PathVariable UUID specializationId) {
    return new ResponseEntity<>(DoctorService.removeSpecializationFromDoctor(doctorId, specializationId), HttpStatus.OK);
}
}
