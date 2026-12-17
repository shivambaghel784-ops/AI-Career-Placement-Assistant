package com.shivam.careerassistant.controller;

import com.shivam.careerassistant.dto.ResumeAnalysisResponse;
import com.shivam.careerassistant.service.ResumeService;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/resumes")
@CrossOrigin(origins = "http://localhost:5173")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping(
            value = "/analyze",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResumeAnalysisResponse analyzeResume(
            @RequestParam("studentId") Long studentId,
            @RequestParam("file") MultipartFile file) {

        return resumeService.analyzeResume(studentId, file);
    }

    @GetMapping("/student/{studentId}")
    public List<ResumeAnalysisResponse> getStudentAnalyses(
            @PathVariable Long studentId) {

        return resumeService.getStudentAnalyses(studentId);
    }
}
