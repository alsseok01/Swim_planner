package org.hknu.swim_planer.repo;

import org.hknu.swim_planer.entity.DailyWorkSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DailyWorkScheduleRepository extends JpaRepository<DailyWorkSchedule, Long> {
    // 직원 ID와 근무 날짜로 안전근무 일정 목록 조회
    List<DailyWorkSchedule> findByMemberIdAndWorkDate(Long memberId, LocalDate workDate);
}