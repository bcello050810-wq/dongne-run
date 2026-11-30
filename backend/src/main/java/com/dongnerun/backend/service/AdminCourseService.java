package com.dongnerun.backend.service;

import com.dongnerun.backend.data.CourseType;
import com.dongnerun.backend.data.RecommendLog;
import com.dongnerun.backend.data.RecommendLogRepository;
import com.dongnerun.backend.data.RunningCourse;
import com.dongnerun.backend.data.RunningCourseRepository;
import com.dongnerun.backend.service.dto.CourseRequest;
import com.dongnerun.backend.service.dto.CourseResponse;
import com.dongnerun.backend.service.dto.StatsResponse;
import com.dongnerun.backend.service.dto.StatsResponse.DailyCount;
import com.dongnerun.backend.service.dto.StatsResponse.TargetKmCount;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 관리자 기능: 코스 수동 등록·수정·삭제와 차트용 통계.
 */
@Service
public class AdminCourseService {

    private static final int STATS_DAYS = 7;

    private final RunningCourseRepository courseRepository;
    private final RecommendLogRepository logRepository;

    public AdminCourseService(RunningCourseRepository courseRepository, RecommendLogRepository logRepository) {
        this.courseRepository = courseRepository;
        this.logRepository = logRepository;
    }

    @Transactional
    public CourseResponse create(CourseRequest request) {
        RunningCourse saved = courseRepository.save(request.toEntity());
        return CourseResponse.of(saved);
    }

    /**
     * save()를 따로 부르지 않는다. 트랜잭션 안에서 엔티티 값을 바꾸면 커밋 시점에 JPA가 UPDATE를 실행한다(변경 감지).
     */
    @Transactional
    public CourseResponse update(Long id, CourseRequest request) {
        RunningCourse course = findCourse(id);
        course.update(request.name(), request.type(), request.startLatitude(), request.startLongitude(),
                request.distanceMeters(), request.flat(), request.flatEvidence(), request.directions());
        return CourseResponse.of(course);
    }

    @Transactional
    public void delete(Long id) {
        courseRepository.delete(findCourse(id));
    }

    @Transactional(readOnly = true)
    public StatsResponse stats() {
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.minusDays(STATS_DAYS - 1);
        List<RecommendLog> logs = logRepository.findByCreatedAtGreaterThanEqual(firstDay.atStartOfDay());

        Map<LocalDate, Long> countByDate = logs.stream()
                .collect(Collectors.groupingBy(log -> log.getCreatedAt().toLocalDate(), Collectors.counting()));
        List<DailyCount> daily = IntStream.range(0, STATS_DAYS)
                .mapToObj(firstDay::plusDays)
                .map(date -> new DailyCount(date.toString(), countByDate.getOrDefault(date, 0L)))
                .toList();

        Map<Integer, Long> countByTarget = logs.stream()
                .collect(Collectors.groupingBy(RecommendLog::getTargetKm, TreeMap::new, Collectors.counting()));
        List<TargetKmCount> targets = countByTarget.entrySet().stream()
                .map(entry -> new TargetKmCount(entry.getKey(), entry.getValue()))
                .toList();

        return new StatsResponse(
                courseRepository.count(),
                courseRepository.countByFlatTrue(),
                courseRepository.countByType(CourseType.LOOP),
                courseRepository.countByType(CourseType.OUT_AND_BACK),
                daily,
                targets);
    }

    private RunningCourse findCourse(Long id) {
        return courseRepository.findById(id).orElseThrow(() -> new CourseNotFoundException(id));
    }
}