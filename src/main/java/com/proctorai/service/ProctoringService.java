package com.proctorai.service;

import com.proctorai.model.Result;
import com.proctorai.model.StrikeLog;
import com.proctorai.repository.ResultRepository;
import com.proctorai.repository.StrikeLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ProctoringService {

    @Autowired
    private StrikeLogRepository strikeLogRepository;

    @Autowired
    private ResultRepository resultRepository;

    public int logStrike(Long resultId, String violationType) {
        Result result = resultRepository.findById(resultId)
                .orElseThrow(() -> new RuntimeException("Result/Session not found"));

        StrikeLog strikeLog = new StrikeLog();
        strikeLog.setResult(result);
        strikeLog.setViolationType(violationType);
        strikeLog.setTimestamp(LocalDateTime.now());

        strikeLogRepository.save(strikeLog);

        int strikes = result.getTotalStrikes() + 1;
        result.setTotalStrikes(strikes);

        // Strict 2-strike rule: 1 warning, 2nd termination.
        if (strikes >= 2) {
            result.setStatus("TERMINATED");
        }
        resultRepository.save(result);
        return strikes;
    }
}
