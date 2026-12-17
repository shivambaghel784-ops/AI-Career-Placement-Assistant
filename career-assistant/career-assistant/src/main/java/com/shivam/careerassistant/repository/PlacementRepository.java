package com.shivam.careerassistant.repository;

import com.shivam.careerassistant.entity.PlacementApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PlacementRepository
        extends JpaRepository<PlacementApplication, Long> {

    List<PlacementApplication> findByStudentIdOrderByAppliedDateDesc(Long studentId);
}