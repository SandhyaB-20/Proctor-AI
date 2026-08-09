package com.proctorai.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "strike_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StrikeLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "result_id")
    @JsonIgnore
    private Result result;

    private String violationType; // TAB_SWITCH, FOCUS_LOSS
    private LocalDateTime timestamp;
}
