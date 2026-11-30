package com.dongnerun.backend.data;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecommendLogRepository extends JpaRepository<RecommendLog, Long> {

    // created_at 인덱스를 타고 최근 기록만 가져온다.
    List<RecommendLog> findByCreatedAtGreaterThanEqual(LocalDateTime from);
}