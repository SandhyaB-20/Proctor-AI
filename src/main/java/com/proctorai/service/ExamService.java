package com.proctorai.service;

import com.proctorai.model.Exam;
import com.proctorai.model.Question;
import com.proctorai.model.Result;
import com.proctorai.model.User;
import com.proctorai.repository.ExamRepository;
import com.proctorai.repository.QuestionRepository;
import com.proctorai.repository.ResultRepository;
import com.proctorai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ExamService {

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private ResultRepository resultRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Exam> getAllExams() {
        return examRepository.findAll();
    }

    public Exam getExamById(Long id) {
        return examRepository.findById(id).orElse(null);
    }

    public Result startExam(Long userId, Long examId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Exam exam = examRepository.findById(examId).orElseThrow(() -> new RuntimeException("Exam not found"));

        Result result = new Result();
        result.setUser(user);
        result.setExam(exam);
        result.setScore(0);
        result.setTotalStrikes(0);
        result.setStatus("IN_PROGRESS");
        result.setTimestamp(LocalDateTime.now());

        return resultRepository.save(result);
    }

    public Result submitExam(Long userId, Long examId, Map<Long, String> answers) {
        // Find the most recent IN_PROGRESS result for this user and exam
        Result result = resultRepository.findByUserId(userId).stream()
                .filter(r -> r.getExam().getId().equals(examId) && "IN_PROGRESS".equals(r.getStatus()))
                .max(Comparator.comparing(Result::getTimestamp)) // Get the most recent one if multiple exist
                .orElse(new Result()); // Fallback to new if not found (shouldn't happen if flow is correct)

        User user;
        Exam exam;

        if (result.getId() == null) {
            // If no IN_PROGRESS result was found, create a new one
            user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
            exam = examRepository.findById(examId).orElseThrow(() -> new RuntimeException("Exam not found"));
            result.setUser(user);
            result.setExam(exam);
            result.setTotalStrikes(0); // Initialize strikes for a new result
        } else {
            // If an IN_PROGRESS result was found, use its user and exam
            user = result.getUser();
            exam = result.getExam();
        }

        int score = 0;
        for (Map.Entry<Long, String> entry : answers.entrySet()) {
            Long questionId = entry.getKey();
            String userAnswer = entry.getValue();

            Optional<Question> questionOpt = questionRepository.findById(questionId);
            if (questionOpt.isPresent()) {
                if (questionOpt.get().getCorrectAnswer().equalsIgnoreCase(userAnswer)) {
                    score++;
                }
            }
        }

        result.setScore(score);
        result.setStatus("COMPLETED");
        result.setTimestamp(LocalDateTime.now());

        return resultRepository.save(result);
    }
}
