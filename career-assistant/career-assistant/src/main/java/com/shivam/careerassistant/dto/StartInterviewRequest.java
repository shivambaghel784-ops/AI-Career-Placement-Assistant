package com.shivam.careerassistant.dto;

public class StartInterviewRequest {

    private Long studentId;
    private String topic;

    public StartInterviewRequest() {
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
}