package com.shivam.careerassistant.controller;

import com.shivam.careerassistant.dto.JobRecommendationResponse;
import com.shivam.careerassistant.entity.Job;
import com.shivam.careerassistant.service.JobService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "http://localhost:5173")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping
    public Job addJob(@RequestBody Job job) {
        return jobService.addJob(job);
    }

    @GetMapping
    public List<Job> getAllJobs() {
        return jobService.getAllJobs();
    }

    @GetMapping("/recommend/{studentId}")
    public List<JobRecommendationResponse> recommendJobs(
            @PathVariable Long studentId) {

        return jobService.recommendJobs(studentId);
    }
}