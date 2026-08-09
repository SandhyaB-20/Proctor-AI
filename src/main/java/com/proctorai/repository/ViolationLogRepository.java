package com.proctorai.repository;

import com.proctorai.model.ViolationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ViolationLogRepository extends JpaRepository<ViolationLog, Long> {
    List<ViolationLog> findByUserIdAndExamId(Long userId, Long examId);

    List<ViolationLog> findByResultId(Long resultId);

    long countByUserIdAndExamId(Long userId, Long examId);
}
