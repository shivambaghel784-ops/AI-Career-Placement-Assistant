package com.shivam.careerassistant.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shivam.careerassistant.dto.InterviewResponse;
import com.shivam.careerassistant.entity.InterviewSession;
import com.shivam.careerassistant.repository.InterviewRepository;
import com.shivam.careerassistant.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class InterviewService {

    private static final int TOTAL_QUESTIONS = 5;

    private final OllamaService ollamaService;
    private final InterviewRepository interviewRepository;
    private final StudentRepository studentRepository;
    private final ObjectMapper objectMapper;

    public InterviewService(
            OllamaService ollamaService,
            InterviewRepository interviewRepository,
            StudentRepository studentRepository,
            ObjectMapper objectMapper) {

        this.ollamaService = ollamaService;
        this.interviewRepository = interviewRepository;
        this.studentRepository = studentRepository;
        this.objectMapper = objectMapper;
    }

    public InterviewResponse startInterview(Long studentId, String topic) {

        if (studentId == null || !studentRepository.existsById(studentId)) {
            throw new IllegalArgumentException("Student not found. Please provide a valid student ID.");
        }

        if (topic == null || topic.isBlank()) {
            throw new IllegalArgumentException("Interview topic is required.");
        }

        String cleanTopic = topic.trim();

        String prompt = """
                You are a professional technical interviewer.
                Generate exactly 5 beginner-to-intermediate interview questions
                about: %s

                Rules:
                - Each question must be on a separate line.
                - Number the questions from 1 to 5.
                - Do not write answers or explanations.
                - Do not add an introduction or conclusion.
                """.formatted(cleanTopic);

        String aiOutput = ollamaService.generateResponse(prompt);
        List<String> questions = extractQuestions(aiOutput);

        if (questions.size() != TOTAL_QUESTIONS) {
            throw new RuntimeException(
                    "AI did not generate exactly 5 questions. Please try again."
            );
        }

        try {
            InterviewSession session = new InterviewSession();
            session.setStudentId(studentId);
            session.setTopic(cleanTopic);
            session.setQuestionsJson(objectMapper.writeValueAsString(questions));
            session.setAnswersJson("[]");
            session.setFeedbackJson("[]");
            session.setCurrentQuestionIndex(0);
            session.setTotalScore(0);
            session.setStatus("IN_PROGRESS");

            session = interviewRepository.save(session);

            return createStartResponse(session, questions);

        } catch (Exception exception) {
            throw new RuntimeException("Could not save interview session.", exception);
        }
    }

    public InterviewResponse submitAnswer(Long interviewId, String answer) {

        if (answer == null || answer.isBlank()) {
            throw new IllegalArgumentException("Please enter your answer.");
        }

        InterviewSession session = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new IllegalArgumentException("Interview session not found."));

        if (!"IN_PROGRESS".equals(session.getStatus())) {
            throw new IllegalArgumentException("This interview has already been completed.");
        }

        try {
            List<String> questions = readStringList(session.getQuestionsJson());
            List<String> answers = readStringList(session.getAnswersJson());
            List<String> feedbackList = readStringList(session.getFeedbackJson());

            int index = session.getCurrentQuestionIndex();

            if (index >= questions.size()) {
                throw new IllegalArgumentException("No questions are remaining.");
            }

            String currentQuestion = questions.get(index);

            String prompt = """
                    You are a fair technical interview evaluator.

                    Topic: %s
                    Interview question: %s
                    Student answer: %s

                    Evaluate the answer and return exactly this format:
                    SCORE: [integer from 0 to 10]
                    FEEDBACK: [short explanation of what is correct or incorrect]
                    SUGGESTION: [one practical improvement]

                    Give marks based on correctness, clarity and completeness.
                    Do not give marks just for writing a long answer.
                    """.formatted(session.getTopic(), currentQuestion, answer);

            String aiOutput = ollamaService.generateResponse(prompt);

            int score = extractScore(aiOutput);
            String feedback = extractField(aiOutput, "FEEDBACK:");
            String suggestion = extractField(aiOutput, "SUGGESTION:");

            answers.add(answer.trim());
            feedbackList.add(
                    "Score: " + score + "/10. " + feedback + " Suggestion: " + suggestion
            );

            session.setAnswersJson(objectMapper.writeValueAsString(answers));
            session.setFeedbackJson(objectMapper.writeValueAsString(feedbackList));
            session.setTotalScore(session.getTotalScore() + score);
            session.setCurrentQuestionIndex(index + 1);

            boolean completed = index + 1 >= questions.size();

            if (completed) {
                session.setStatus("COMPLETED");
            }

            interviewRepository.save(session);

            InterviewResponse response = new InterviewResponse();
            response.setInterviewId(session.getId());
            response.setStudentId(session.getStudentId());
            response.setTopic(session.getTopic());
            response.setQuestion(currentQuestion);
            response.setQuestionNumber(index + 1);
            response.setTotalQuestions(TOTAL_QUESTIONS);
            response.setAnswerScore(score);
            response.setTotalScore(session.getTotalScore());
            response.setFeedback(feedback);
            response.setSuggestion(suggestion);
            response.setStatus(session.getStatus());

            if (!completed) {
                response.setQuestion(questions.get(index + 1));
                response.setQuestionNumber(index + 2);
            } else {
                response.setQuestion("Interview completed!");
            }

            return response;

        } catch (IllegalArgumentException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new RuntimeException("Could not evaluate your answer.", exception);
        }
    }

    public List<InterviewSession> getStudentInterviews(Long studentId) {

        if (!studentRepository.existsById(studentId)) {
            throw new IllegalArgumentException("Student not found.");
        }

        return interviewRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    private InterviewResponse createStartResponse(
            InterviewSession session,
            List<String> questions) {

        InterviewResponse response = new InterviewResponse();
        response.setInterviewId(session.getId());
        response.setStudentId(session.getStudentId());
        response.setTopic(session.getTopic());
        response.setQuestion(questions.get(0));
        response.setQuestionNumber(1);
        response.setTotalQuestions(TOTAL_QUESTIONS);
        response.setTotalScore(0);
        response.setStatus(session.getStatus());
        response.setQuestions(questions);
        response.setCreatedAt(session.getCreatedAt());

        return response;
    }

    private List<String> extractQuestions(String output) {

        List<String> questions = new ArrayList<>();
        String[] lines = output.split("\\R");

        for (String line : lines) {
            String cleaned = line.trim()
                    .replaceFirst("^\\s*\\d+[.)\\-:]\\s*", "")
                    .replaceFirst("^[-*]\\s*", "")
                    .trim();

            if (!cleaned.isBlank()
                    && !cleaned.toLowerCase().startsWith("here are")
                    && !cleaned.toLowerCase().startsWith("questions:")) {
                questions.add(cleaned);
            }
        }

        if (questions.size() > TOTAL_QUESTIONS) {
            return new ArrayList<>(questions.subList(0, TOTAL_QUESTIONS));
        }

        return questions;
    }

    private int extractScore(String output) {

        Matcher matcher = Pattern.compile(
                "(?im)^\\s*SCORE\\s*:\\s*(\\d{1,2})"
        ).matcher(output);

        if (!matcher.find()) {
            throw new RuntimeException("AI response did not contain a valid score.");
        }

        int score = Integer.parseInt(matcher.group(1));

        if (score < 0 || score > 10) {
            throw new RuntimeException("AI returned a score outside 0 to 10.");
        }

        return score;
    }

    private String extractField(String output, String fieldName) {

        String[] lines = output.split("\\R");

        for (String line : lines) {
            if (line.trim().toUpperCase().startsWith(fieldName)) {
                return line.substring(line.indexOf(':') + 1).trim();
            }
        }

        return "No feedback provided.";
    }

    private List<String> readStringList(String json) throws Exception {
        return objectMapper.readValue(
                json,
                new TypeReference<List<String>>() {}
        );
    }
}