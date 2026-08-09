package com.proctorai.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "results")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "exam_id")
    private Exam exam;

    private int score;
    private int totalStrikes;
    private String status; // COMPLETED, TERMINATED
    private LocalDateTime timestamp;

    @OneToMany(mappedBy = "result", cascade = CascadeType.ALL)
    private List<StrikeLog> strikeLogs;
}
