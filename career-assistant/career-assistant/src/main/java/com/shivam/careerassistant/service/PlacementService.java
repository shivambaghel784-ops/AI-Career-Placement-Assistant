package com.shivam.careerassistant.service;

import com.shivam.careerassistant.entity.PlacementApplication;
import com.shivam.careerassistant.repository.PlacementRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlacementService {

    private final PlacementRepository placementRepository;

    public PlacementService(PlacementRepository placementRepository) {
        this.placementRepository = placementRepository;
    }

    public PlacementApplication addApplication(PlacementApplication application) {
        return placementRepository.save(application);
    }

    public List<PlacementApplication> getStudentApplications(Long studentId) {
        return placementRepository
                .findByStudentIdOrderByAppliedDateDesc(studentId);
    }

    public PlacementApplication updateApplication(
            Long id, PlacementApplication updatedApplication) {

        PlacementApplication existing = placementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        existing.setCompanyName(updatedApplication.getCompanyName());
        existing.setJobRole(updatedApplication.getJobRole());
        existing.setJobType(updatedApplication.getJobType());
        existing.setStatus(updatedApplication.getStatus());
        existing.setAppliedDate(updatedApplication.getAppliedDate());
        existing.setInterviewDate(updatedApplication.getInterviewDate());
        existing.setNotes(updatedApplication.getNotes());

        return placementRepository.save(existing);
    }

    public void deleteApplication(Long id) {
        if (!placementRepository.existsById(id)) {
            throw new RuntimeException("Application not found");
        }

        placementRepository.deleteById(id);
    }
}