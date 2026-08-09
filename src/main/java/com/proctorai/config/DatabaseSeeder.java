package com.proctorai.config;

import com.proctorai.model.Exam;
import com.proctorai.model.Question;
import com.proctorai.model.User;
import com.proctorai.repository.ExamRepository;
import com.proctorai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            User user = new User();
            user.setUsername("user");
            user.setPassword(passwordEncoder.encode("password"));
            user.setRole("STUDENT");
            userRepository.save(user);

            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ADMIN");
            userRepository.save(admin);
        }

        if (examRepository.count() == 0) {
            Exam exam = new Exam();
            exam.setTitle("General Knowledge Exam");
            exam.setDurationMinutes(30);
            exam.setTotalQuestions(3);

            List<Question> questions = new ArrayList<>();

            Question q1 = new Question();
            q1.setText("What is the capital of France?");
            q1.setOptionA("London");
            q1.setOptionB("Berlin");
            q1.setOptionC("Paris");
            q1.setOptionD("Madrid");
            q1.setCorrectAnswer("Paris");
            q1.setType("MCQ");
            q1.setExam(exam);
            questions.add(q1);

            Question q2 = new Question();
            q2.setText("The earth is flat.");
            q2.setOptionA("True");
            q2.setOptionB("False");
            q2.setCorrectAnswer("False");
            q2.setType("TRUE_FALSE");
            q2.setExam(exam);
            questions.add(q2);

            Question q3 = new Question();
            q3.setText("Who wrote 'Hamlet'?");
            q3.setCorrectAnswer("Shakespeare");
            q3.setType("SHORT_ANSWER");
            q3.setExam(exam);
            questions.add(q3);

            exam.setQuestions(questions);
            examRepository.save(exam);
        }
    }
}
