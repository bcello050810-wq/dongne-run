package com.dongnerun.backend.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;

/**
 * 추천 요청 한 건의 기록. 관리자 차트(일별 요청 수, 목표 거리 비율)에 쓴다.
 * 개인정보를 남기지 않도록 사용자 위치는 저장하지 않는다.
 */
@Entity
@Table(name = "recommend_log")
@Getter
public class RecommendLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "target_km")
    private int targetKm;

    @Column(name = "result_count")
    private int resultCount;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    protected RecommendLog() {
    }

    public RecommendLog(int targetKm, int resultCount) {
        this.targetKm = targetKm;
        this.resultCount = resultCount;
        this.createdAt = LocalDateTime.now();
    }
}