package org.hknu.swim_planer.repo;

import org.hknu.swim_planer.entity.FixedLesson;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FixedLessonRepository extends JpaRepository<FixedLesson, Long> {
    // dayOfWeek가 Entity에서 String이므로 파라미터도 String으로 통일
    List<FixedLesson> findByMemberIdAndDayOfWeek(Long memberId, String dayOfWeek);
}