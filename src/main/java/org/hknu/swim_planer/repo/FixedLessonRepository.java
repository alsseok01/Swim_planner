package org.hknu.swim_planer.repo;

import org.hknu.swim_planer.entity.FixedLesson;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FixedLessonRepository extends JpaRepository<FixedLesson, Long> {
    // 직원 ID와 요일(예: "MONDAY")로 고정 수업 목록 조회
    List<FixedLesson> findByMemberIdAndDayOfWeek(Long memberId, String dayOfWeek);
    List<FixedLesson> findByMemberId(Long memberId);
}