package com.proctorai.controller;

import com.proctorai.model.Exam;
import com.proctorai.model.ViolationLog;
import com.proctorai.repository.ExamRepository;
import com.proctorai.repository.ViolationLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private ViolationLogRepository violationLogRepository;

    @GetMapping("/exams")
    public ResponseEntity<List<Exam>> getAllExams() {
        return ResponseEntity.ok(examRepository.findAll());
    }

    @GetMapping("/violations")
    public ResponseEntity<List<ViolationLog>> getAllViolations() {
        return ResponseEntity.ok(violationLogRepository.findAll());
    }
}
