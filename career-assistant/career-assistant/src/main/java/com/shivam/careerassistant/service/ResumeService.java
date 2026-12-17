package com.shivam.careerassistant.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shivam.careerassistant.dto.ResumeAnalysisResponse;
import com.shivam.careerassistant.entity.ResumeAnalysis;
import com.shivam.careerassistant.repository.ResumeRepository;
import com.shivam.careerassistant.repository.StudentRepository;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final StudentRepository studentRepository;
    private final OllamaService ollamaService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public ResumeService(
            ResumeRepository resumeRepository,
            StudentRepository studentRepository,
            OllamaService ollamaService) {

        this.resumeRepository = resumeRepository;
        this.studentRepository = studentRepository;
        this.ollamaService = ollamaService;
    }

    public ResumeAnalysisResponse analyzeResume(
            Long studentId,
            MultipartFile file) {

        try {
            if (studentId == null || !studentRepository.existsById(studentId)) {
                throw new IllegalArgumentException("Student not found.");
            }

            if (file == null || file.isEmpty()) {
                throw new IllegalArgumentException("Please upload a PDF file.");
            }

            String fileName = file.getOriginalFilename();

            if (fileName == null ||
                    !fileName.toLowerCase().endsWith(".pdf")) {
                throw new IllegalArgumentException("Only PDF files are allowed.");
            }

            if (file.getSize() > 5 * 1024 * 1024) {
                throw new IllegalArgumentException("PDF size must be below 5 MB.");
            }

            String resumeText;

            try (PDDocument document = Loader.loadPDF(file.getBytes())) {
                PDFTextStripper stripper = new PDFTextStripper();
                resumeText = stripper.getText(document);
            }

            if (resumeText == null || resumeText.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "No readable text found in PDF. Scanned PDFs are not supported yet.");
            }

            if (resumeText.length() > 15000) {
                resumeText = resumeText.substring(0, 15000);
            }

            String prompt = """
                    You are an expert technical resume evaluator.

                    Analyze the following resume for a fresher software developer.

                    Return ONLY valid JSON. Do not use markdown or code fences.

                    Use exactly this JSON structure:
                    {
                      "score": 75,
                      "summary": "Short resume evaluation",
                      "skills": ["Java", "SQL"],
                      "missingKeywords": ["Spring Boot", "REST API"],
                      "suggestions": ["Add project details"]
                    }

                    Rules:
                    - Score must be an integer between 0 and 100.
                    - Skills must be an array of strings.
                    - missingKeywords must be an array of strings.
                    - suggestions must be an array of strings.
                    - Give practical and honest feedback.

                    RESUME:
                    """ + resumeText;

            String aiResponse = ollamaService.generateResponse(prompt);

            JsonNode json = extractJson(aiResponse);

            int score = json.path("score").asInt(-1);

            if (score < 0 || score > 100) {
                throw new IllegalStateException(
                        "AI returned an invalid resume score.");
            }

            String summary = json.path("summary").asText("");

            List<String> skills = readStringList(json.path("skills"));
            List<String> missingKeywords =
                    readStringList(json.path("missingKeywords"));
            List<String> suggestions =
                    readStringList(json.path("suggestions"));

            ResumeAnalysis analysis = new ResumeAnalysis();

            analysis.setStudentId(studentId);
            analysis.setOriginalFileName(fileName);
            analysis.setScore(score);
            analysis.setSummary(summary);
            analysis.setSkillsJson(
                    objectMapper.writeValueAsString(skills));
            analysis.setMissingKeywordsJson(
                    objectMapper.writeValueAsString(missingKeywords));
            analysis.setSuggestionsJson(
                    objectMapper.writeValueAsString(suggestions));

            ResumeAnalysis saved = resumeRepository.save(analysis);

            return convertToResponse(saved);

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not read PDF or process AI response.", exception);
        }
    }

    public List<ResumeAnalysisResponse> getStudentAnalyses(
            Long studentId) {

        if (!studentRepository.existsById(studentId)) {
            throw new IllegalArgumentException("Student not found.");
        }

        return resumeRepository.findAll()
                .stream()
                .filter(item -> item.getStudentId().equals(studentId))
                .sorted((a, b) ->
                        b.getCreatedAt().compareTo(a.getCreatedAt()))
                .map(this::convertToResponse)
                .toList();
    }

    private JsonNode extractJson(String response) throws IOException {

        if (response == null || response.isBlank()) {
            throw new IllegalStateException("AI returned an empty response.");
        }

        int start = response.indexOf("{");
        int end = response.lastIndexOf("}");

        if (start == -1 || end <= start) {
            throw new IllegalStateException(
                    "AI response does not contain valid JSON.");
        }

        return objectMapper.readTree(
                response.substring(start, end + 1));
    }

    private List<String> readStringList(JsonNode node) {

        List<String> result = new ArrayList<>();

        if (node != null && node.isArray()) {
            for (JsonNode item : node) {
                if (item.isTextual()) {
                    result.add(item.asText());
                }
            }
        }

        return result;
    }

    private ResumeAnalysisResponse convertToResponse(
            ResumeAnalysis analysis) {

        try {
            ResumeAnalysisResponse response =
                    new ResumeAnalysisResponse();

            response.setId(analysis.getId());
            response.setStudentId(analysis.getStudentId());
            response.setFileName(analysis.getOriginalFileName());
            response.setScore(analysis.getScore());
            response.setSummary(analysis.getSummary());

            response.setSkills(
                    objectMapper.readValue(
                            analysis.getSkillsJson(),
                            objectMapper.getTypeFactory()
                                    .constructCollectionType(List.class, String.class)));

            response.setMissingKeywords(
                    objectMapper.readValue(
                            analysis.getMissingKeywordsJson(),
                            objectMapper.getTypeFactory()
                                    .constructCollectionType(List.class, String.class)));

            response.setSuggestions(
                    objectMapper.readValue(
                            analysis.getSuggestionsJson(),
                            objectMapper.getTypeFactory()
                                    .constructCollectionType(List.class, String.class)));

            response.setCreatedAt(analysis.getCreatedAt());

            return response;

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Could not prepare resume response.", exception);
        }
    }
}