package com.shivam.careerassistant.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shivam.careerassistant.dto.JobRecommendationResponse;
import com.shivam.careerassistant.entity.Job;
import com.shivam.careerassistant.entity.ResumeAnalysis;
import com.shivam.careerassistant.entity.Student;
import com.shivam.careerassistant.repository.JobRepository;
import com.shivam.careerassistant.repository.ResumeRepository;
import com.shivam.careerassistant.repository.StudentRepository;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final StudentRepository studentRepository;
    private final ResumeRepository resumeRepository;
    private final ObjectMapper objectMapper;

    public JobService(
            JobRepository jobRepository,
            StudentRepository studentRepository,
            ResumeRepository resumeRepository,
            ObjectMapper objectMapper) {

        this.jobRepository = jobRepository;
        this.studentRepository = studentRepository;
        this.resumeRepository = resumeRepository;
        this.objectMapper = objectMapper;
    }

    public Job addJob(Job job) {

        if (job.getTitle() == null || job.getTitle().isBlank()) {
            throw new IllegalArgumentException("Job title is required");
        }

        if (job.getCompany() == null || job.getCompany().isBlank()) {
            throw new IllegalArgumentException("Company name is required");
        }

        return jobRepository.save(job);
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    public List<JobRecommendationResponse> recommendJobs(Long studentId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new RuntimeException("Student not found: " + studentId));

        List<String> studentSkills = new ArrayList<>();

        List<ResumeAnalysis> analyses =
                resumeRepository.findByStudentIdOrderByCreatedAtDesc(studentId);

        if (!analyses.isEmpty()) {
            String skillsJson = analyses.get(0).getSkillsJson();

            try {
                if (skillsJson != null && !skillsJson.isBlank()) {
                    studentSkills = objectMapper.readValue(
                            skillsJson,
                            new TypeReference<List<String>>() {}
                    );
                }
            } catch (Exception exception) {
                throw new RuntimeException(
                        "Could not read skills from resume analysis",
                        exception
                );
            }
        }

        List<String> normalizedSkills = studentSkills.stream()
                .filter(Objects::nonNull)
                .map(skill -> skill.trim().toLowerCase())
                .filter(skill -> !skill.isEmpty())
                .collect(Collectors.toList());

        String careerGoal = student.getCareerGoal() == null
                ? ""
                : student.getCareerGoal().toLowerCase();

        List<JobRecommendationResponse> recommendations =
                new ArrayList<>();

        for (Job job : jobRepository.findByActiveTrue()) {

            List<String> requiredSkills = Arrays.stream(
                            Optional.ofNullable(job.getRequiredSkills())
                                    .orElse("")
                                    .split(",")
                    )
                    .map(String::trim)
                    .filter(skill -> !skill.isEmpty())
                    .toList();

            List<String> matchedSkills = requiredSkills.stream()
                    .filter(required ->
                            normalizedSkills.contains(required.toLowerCase()))
                    .toList();

            int skillScore = requiredSkills.isEmpty()
                    ? 0
                    : (matchedSkills.size() * 80) / requiredSkills.size();

            boolean goalMatches =
                    !careerGoal.isBlank()
                    && (job.getTitle().toLowerCase().contains(careerGoal)
                    || careerGoal.contains(job.getTitle().toLowerCase()));

            int goalScore = goalMatches ? 20 : 0;

            int finalScore = Math.min(100, skillScore + goalScore);

            JobRecommendationResponse response =
                    new JobRecommendationResponse();

            response.setJobId(job.getId());
            response.setTitle(job.getTitle());
            response.setCompany(job.getCompany());
            response.setLocation(job.getLocation());
            response.setJobType(job.getJobType());
            response.setRequiredSkills(job.getRequiredSkills());
            response.setDescription(job.getDescription());
            response.setApplyUrl(job.getApplyUrl());
            response.setMatchScore(finalScore);
            response.setMatchedSkills(matchedSkills);

            recommendations.add(response);
        }

        recommendations.sort(
                Comparator.comparingInt(
                        JobRecommendationResponse::getMatchScore
                ).reversed()
        );

        return recommendations;
    }
}