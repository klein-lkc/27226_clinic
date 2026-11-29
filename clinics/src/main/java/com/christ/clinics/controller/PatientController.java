package com.christ.clinics.controller;

import java.util.List;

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
import com.christ.clinics.service.PatientService;
import com.christ.clinics.domain.Patient;

@RestController 
@RequestMapping ("/api/patients")
public class PatientController {

    @Autowired
    private PatientService patientService;

    @PostMapping("/save")
    public ResponseEntity<Patient> savePatient(@RequestBody Patient patient) {
        Patient saved = patientService.save(patient);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Patient>> getAllPatients() {
        return new ResponseEntity<>(patientService.getAllPatients(), HttpStatus.OK);
    }

    // A1
    @GetMapping("/by-last-name")
    public ResponseEntity<List<Patient>> findByLastName(@RequestParam String lastName) {
        return new ResponseEntity<>(patientService.findByLastName(lastName), HttpStatus.OK);
    }

    // B4
    @GetMapping("/of-doctor/{doctorId}")
    public ResponseEntity<?> findPatientsOfDoctor(@PathVariable java.util.UUID doctorId) {
        Object result = patientService.findPatientsOfDoctor(doctorId);
        if (result instanceof String) {
            return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    // C2
    @GetMapping("/frequent")
    public ResponseEntity<List<Patient>> findFrequent(@RequestParam long min) {
        return new ResponseEntity<>(patientService.findFrequentPatients(min), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatientById(@PathVariable java.util.UUID id) {
        return new ResponseEntity<>(patientService.getPatientById(id), HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Patient> updatePatient(@PathVariable java.util.UUID id, @RequestBody Patient patient) {
        Patient updated = patientService.updatePatient(id, patient);
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePatient(@PathVariable java.util.UUID id) {
        patientService.deletePatientById(id);
        return new ResponseEntity<>("Patient deleted successfully", HttpStatus.OK);
    }
}
