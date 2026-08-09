package com.proctorai.controller;

import com.proctorai.model.Exam;
import com.proctorai.model.Result;
import com.proctorai.service.ExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exams")
public class ExamController {

    @Autowired
    private ExamService examService;

    @GetMapping
    public List<Exam> getAllExams() {
        return examService.getAllExams();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Exam> getExamById(@PathVariable Long id) {
        Exam exam = examService.getExamById(id);
        return exam != null ? ResponseEntity.ok(exam) : ResponseEntity.notFound().build();
    }

    @PostMapping("/start")
    public ResponseEntity<Long> startExam(@RequestParam Long userId, @RequestParam Long examId) {
        try {
            Result result = examService.startExam(userId, examId);
            return ResponseEntity.ok(result.getId());
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{examId}/submit")
    public ResponseEntity<Result> submitExam(@PathVariable Long examId, @RequestParam Long userId,
            @RequestBody Map<Long, String> answers) {
        try {
            Result result = examService.submitExam(userId, examId, answers);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
