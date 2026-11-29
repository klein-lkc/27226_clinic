package com.christ.clinics.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.christ.clinics.domain.Doctor;
import com.christ.clinics.service.AppointmentService;
import com.christ.clinics.service.DoctorService;

@RestController 
@RequestMapping ("/api/doctors")
public class DashboardController {
    @Autowired
    private DoctorService DoctorService;

    @Autowired
    private AppointmentService appointmentService;

    @PostMapping("/save")
    public ResponseEntity<Doctor> saveDoctor(@RequestBody Doctor doctor) {
        Doctor saved = DoctorService.saveDoctor(doctor);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        return new ResponseEntity<>(DoctorService.getAllDoctors(), HttpStatus.OK);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Doctor>> searchDoctors(@RequestParam String name) {
        return new ResponseEntity<>(DoctorService.searchByName(name), HttpStatus.OK);
    }

    // Bonus — workload of the doctors between two dates
    @GetMapping("/workload")
    public ResponseEntity<List<Object[]>> getWorkload(@RequestParam String start, @RequestParam String end) {
        return new ResponseEntity<>(
                appointmentService.getDoctorWorkload(LocalDate.parse(start), LocalDate.parse(end)),
                HttpStatus.OK);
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

    // D1 — agenda of a doctor for one day, without the CANCELLED appointments
    @GetMapping("/{doctorId}/agenda")
    public ResponseEntity<?> getAgenda(@PathVariable UUID doctorId, @RequestParam String date) {
        Object result = appointmentService.getDoctorAgenda(doctorId, LocalDate.parse(date));
        if (result instanceof String) {
            return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    // A4 — move a doctor to another office
    @PatchMapping("/{doctorId}/office")
    public ResponseEntity<String> changeOffice(@PathVariable UUID doctorId, @RequestParam int officeNumber) {
        String result = DoctorService.changeOffice(doctorId, officeNumber);
        if ("The doctor with that id does not exist".equals(result)
                || "The office with that office number does not exist".equals(result)) {
            return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
        }
        if ("That office is taken by other doctor".equals(result)) {
            return new ResponseEntity<>(result, HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    // A1 — add one specialization to a doctor
    @PutMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<String> addSpecialization(@PathVariable UUID doctorId, @PathVariable UUID specializationId) {
        String result = DoctorService.addSpecializationToDoctor(doctorId, specializationId);
        if ("The doctor with that id does not exist".equals(result)
                || "That specialization does not exist".equals(result)) {
            return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
        }
        if ("The doctor already has that specialization".equals(result)) {
            return new ResponseEntity<>(result, HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    // A2 — remove one specialization from a doctor
    @DeleteMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<String> removeSpecialization(@PathVariable UUID doctorId, @PathVariable UUID specializationId) {
        String result = DoctorService.removeSpecializationFromDoctor(doctorId, specializationId);
        if ("The doctor with that id does not exist".equals(result)
                || "That specialization does not exist".equals(result)) {
            return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
        }
        if ("The doctor does not have that specialization".equals(result)) {
            return new ResponseEntity<>(result, HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(result, HttpStatus.OK);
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
}
