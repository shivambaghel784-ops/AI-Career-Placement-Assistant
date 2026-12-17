package com.shivam.careerassistant.controller;

import com.shivam.careerassistant.entity.PlacementApplication;
import com.shivam.careerassistant.service.PlacementService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/placements")
@CrossOrigin(origins = "http://localhost:5173")
public class PlacementController {

    private final PlacementService placementService;

    public PlacementController(PlacementService placementService) {
        this.placementService = placementService;
    }

    @PostMapping
    public PlacementApplication addApplication(
            @RequestBody PlacementApplication application) {
        return placementService.addApplication(application);
    }

    @GetMapping("/student/{studentId}")
    public List<PlacementApplication> getStudentApplications(
            @PathVariable Long studentId) {
        return placementService.getStudentApplications(studentId);
    }

    @PutMapping("/{id}")
    public PlacementApplication updateApplication(
            @PathVariable Long id,
            @RequestBody PlacementApplication application) {
        return placementService.updateApplication(id, application);
    }

    @DeleteMapping("/{id}")
    public String deleteApplication(@PathVariable Long id) {
        placementService.deleteApplication(id);
        return "Placement application deleted successfully";
    }
}