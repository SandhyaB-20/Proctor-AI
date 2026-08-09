package com.proctorai.controller;

import com.proctorai.model.ViolationType;
import com.proctorai.service.ProctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/proctor")
@CrossOrigin(origins = "*") // Allow frontend to call
public class ProctorController {

    @Autowired
    private ProctorService proctorService;

    @PostMapping("/violation")
    public ResponseEntity<?> reportViolation(@RequestBody Map<String, Object> payload) {
        try {
            Long userId = Long.valueOf(payload.get("userId").toString());
            Long examId = Long.valueOf(payload.get("examId").toString());
            Long resultId = payload.containsKey("resultId") ? Long.valueOf(payload.get("resultId").toString()) : null;
            String violationTypeStr = payload.get("violationType").toString();
            String details = payload.containsKey("details") ? payload.get("details").toString() : "";

            ViolationType violationType = ViolationType.valueOf(violationTypeStr);

            proctorService.logViolation(userId, examId, resultId, violationType, details);
            boolean terminate = proctorService.shouldTerminateExam(userId, examId, resultId);
            int totalScore = proctorService.calculateTotalScore(userId, examId, resultId);

            return ResponseEntity.ok(Map.of(
                    "status", "logged",
                    "totalScore", totalScore,
                    "terminate", terminate,
                    "message", terminate ? "Exam terminated due to high violation score." : "Violation logged."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/status/{userId}/{examId}")
    public ResponseEntity<?> getProctorStatus(@PathVariable Long userId, @PathVariable Long examId,
            @RequestParam(required = false) Long resultId) {
        int totalScore = proctorService.calculateTotalScore(userId, examId, resultId);
        boolean terminate = proctorService.shouldTerminateExam(userId, examId, resultId);

        return ResponseEntity.ok(Map.of(
                "totalScore", totalScore,
                "terminate", terminate));
    }
}
