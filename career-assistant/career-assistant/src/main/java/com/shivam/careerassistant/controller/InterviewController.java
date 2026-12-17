package com.shivam.careerassistant.controller;

import com.shivam.careerassistant.dto.AnswerSubmissionRequest;
import com.shivam.careerassistant.dto.InterviewResponse;
import com.shivam.careerassistant.dto.StartInterviewRequest;
import com.shivam.careerassistant.entity.InterviewSession;
import com.shivam.careerassistant.service.InterviewService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interviews")
@CrossOrigin(origins = "http://localhost:5173")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @PostMapping("/start")
    public InterviewResponse startInterview(
            @RequestBody StartInterviewRequest request) {

        return interviewService.startInterview(
                request.getStudentId(),
                request.getTopic()
        );
    }

    @PostMapping("/{interviewId}/answer")
    public InterviewResponse submitAnswer(
            @PathVariable Long interviewId,
            @RequestBody AnswerSubmissionRequest request) {

        return interviewService.submitAnswer(
                interviewId,
                request.getAnswer()
        );
    }

    @GetMapping("/student/{studentId}")
    public List<InterviewSession> getStudentInterviews(
            @PathVariable Long studentId) {

        return interviewService.getStudentInterviews(studentId);
    }
}