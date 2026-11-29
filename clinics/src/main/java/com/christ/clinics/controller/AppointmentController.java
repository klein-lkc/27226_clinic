package com.christ.clinics.controller;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.christ.clinics.domain.Appointment;
import com.christ.clinics.domain.AppointmentStatus;
import com.christ.clinics.service.AppointmentService;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping("/save")
    public ResponseEntity<String> saveAppointment(
            @RequestBody Appointment appointment,
            @RequestParam String ssn,
            @RequestParam String doctorFirstName,
            @RequestParam String doctorLastName) {

        String result = appointmentService.saveAppointment(appointment, ssn, doctorFirstName, doctorLastName);
        // A4 — HTTP 409 when doctor already booked
        if ("Doctor is already booked on that date".equals(result)) {
            return new ResponseEntity<>(result, HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    // A2
    @GetMapping("/by-status")
    public ResponseEntity<List<Appointment>> findByStatus(@RequestParam AppointmentStatus status) {
        return new ResponseEntity<>(appointmentService.findByStatus(status), HttpStatus.OK);
    }

    // A3
    @GetMapping("/between")
    public ResponseEntity<List<Appointment>> findBetween(@RequestParam String start, @RequestParam String end) {
        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);
        return new ResponseEntity<>(
                appointmentService.findBetween(Date.valueOf(startDate), Date.valueOf(endDate)),
                HttpStatus.OK);
    }

    // C1
    @GetMapping("/stats/by-status")
    public ResponseEntity<List<Object[]>> countByStatus() {
        return new ResponseEntity<>(appointmentService.countByStatus(), HttpStatus.OK);
    }

    // C4
    @PatchMapping("/cancel-day")
    public ResponseEntity<String> cancelDay(@RequestParam UUID doctorId, @RequestParam String date) {
        LocalDate localDate = LocalDate.parse(date);
        return new ResponseEntity<>(
                appointmentService.cancelDay(doctorId, Date.valueOf(localDate)),
                HttpStatus.OK);
    }

    // Bonus — page by page
    @GetMapping("/page")
    public ResponseEntity<Page<Appointment>> getPage(
            @RequestParam int page,
            @RequestParam int size,
            @RequestParam String sort) {
        String[] parts = sort.split(",");
        Sort.Direction direction = parts.length > 1 && parts[1].equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, parts[0]));
        return new ResponseEntity<>(appointmentService.findAllPaged(pageable), HttpStatus.OK);
    }

    // Bonus — delete cancelled before
    @DeleteMapping("/cancelled-before")
    public ResponseEntity<String> deleteCancelledBefore(@RequestParam String date) {
        LocalDate localDate = LocalDate.parse(date);
        return new ResponseEntity<>(
                appointmentService.deleteCancelledBefore(Date.valueOf(localDate)),
                HttpStatus.OK);
    }

    @GetMapping("/doctor/{doctorId}/pending")
public ResponseEntity<List<Appointment>> getPendingForDoctor(@PathVariable UUID doctorId) {
    return new ResponseEntity<>(appointmentService.getPendingAppointmentsForDoctor(doctorId), HttpStatus.OK);
}

@GetMapping("/pending-past")
public ResponseEntity<List<Object[]>> getPendingPast() {
    return new ResponseEntity<>(appointmentService.getPendingPastAppointments(), HttpStatus.OK);
}

@GetMapping("/count-per-doctor")
public ResponseEntity<List<Object[]>> getCountPerDoctor() {
    return new ResponseEntity<>(appointmentService.getAppointmentCountPerDoctor(), HttpStatus.OK);
}

@GetMapping("/by-specialization")
public ResponseEntity<List<Appointment>> getBySpecialization(@RequestParam String specializationName) {
    return new ResponseEntity<>(appointmentService.getAppointmentsBySpecialization(specializationName), HttpStatus.OK);
}

@GetMapping("/doctor/{doctorId}/page")
public ResponseEntity<Page<Appointment>> getDoctorAppointmentsPage(
        @PathVariable UUID doctorId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
    return new ResponseEntity<>(appointmentService.getDoctorAppointmentsPaginated(doctorId, page, size), HttpStatus.OK);
}
}
