package com.shivam.careerassistant.repository;

import com.shivam.careerassistant.entity.InterviewSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewRepository
        extends JpaRepository<InterviewSession, Long> {

    List<InterviewSession> findByStudentIdOrderByCreatedAtDesc(Long studentId);
}