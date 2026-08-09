package com.proctorai.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import com.proctorai.model.Result;

@Entity
@Table(name = "violation_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ViolationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    @ManyToOne
    @JoinColumn(name = "result_id")
    private Result result;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ViolationType violationType;

    private int score; // Points added for this violation

    private LocalDateTime timestamp;

    private String details; // Optional details about the violation
}
