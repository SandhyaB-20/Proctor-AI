package com.proctorai.service;

import com.proctorai.model.Exam;
import com.proctorai.model.User;
import com.proctorai.model.ViolationLog;
import com.proctorai.model.ViolationType;
import com.proctorai.repository.ExamRepository;
import com.proctorai.repository.UserRepository;
import com.proctorai.repository.ViolationLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProctorService {

    @Autowired
    private com.proctorai.repository.ViolationLogRepository violationLogRepository;

    @Autowired
    private com.proctorai.repository.UserRepository userRepository;

    @Autowired
    private com.proctorai.repository.ExamRepository examRepository;

    @Autowired
    private com.proctorai.repository.ResultRepository resultRepository;

    private static final int TERMINATION_THRESHOLD = 50;

    public ViolationLog logViolation(Long userId, Long examId, Long resultId, ViolationType violationType,
            String details) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Exam exam = examRepository.findById(examId).orElseThrow(() -> new RuntimeException("Exam not found"));
        com.proctorai.model.Result result = null;

        if (resultId != null) {
            result = resultRepository.findById(resultId).orElse(null);
        }

        ViolationLog violationLog = new ViolationLog();
        violationLog.setUser(user);
        violationLog.setExam(exam);
        violationLog.setResult(result);
        violationLog.setViolationType(violationType);
        violationLog.setScore(violationType.getPenaltyPoints());
        violationLog.setTimestamp(LocalDateTime.now());
        violationLog.setDetails(details);

        return violationLogRepository.save(violationLog);
    }

    public int calculateTotalScore(Long userId, Long examId, Long resultId) {
        List<ViolationLog> violations;
        if (resultId != null) {
            violations = violationLogRepository.findByResultId(resultId);
        } else {
            // Fallback for backward compatibility or direct calls
            violations = violationLogRepository.findByUserIdAndExamId(userId, examId);
        }
        return violations.stream().mapToInt(ViolationLog::getScore).sum();
    }

    public boolean shouldTerminateExam(Long userId, Long examId, Long resultId) {
        return calculateTotalScore(userId, examId, resultId) >= TERMINATION_THRESHOLD;
    }
}
