package com.christ.clinics.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.christ.clinics.domain.Specialization;
import com.christ.clinics.repository.SpecializationRepository;

@Service
public class SpecializationService {
    private final SpecializationRepository specializationRepository;

    public SpecializationService(SpecializationRepository specializationRepository) {
        this.specializationRepository = specializationRepository;
    }

    public Specialization saveSpecialization(Specialization specialization) {
        return specializationRepository.save(specialization);
    }

    public List<Specialization> getAllSpecializations() {
        return specializationRepository.findAll();
    }

    public Specialization getSpecializationById(UUID id) {
        Optional<Specialization> specialization = specializationRepository.findById(id);
        if (specialization.isPresent()) {
            return specialization.get();
        } else {
            throw new RuntimeException("Specialization not found with id: " + id);
        }
    }

    public Specialization updateSpecialization(UUID id, Specialization updated) {
        Specialization existing = getSpecializationById(id);
        existing.setSpecializationName(updated.getSpecializationName());
        return specializationRepository.save(existing);
    }

    public void deleteSpecialization(UUID id) {
        Specialization existing = getSpecializationById(id);
        specializationRepository.delete(existing);
    }

    // B3
    public List<Specialization> findUnusedSpecializations() {
        return specializationRepository.findUnusedSpecializations();
    }
}
