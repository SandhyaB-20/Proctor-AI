package com.proctorai.repository;

import com.proctorai.model.StrikeLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StrikeLogRepository extends JpaRepository<StrikeLog, Long> {
}
