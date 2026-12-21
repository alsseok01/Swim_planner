package org.hknu.swim_planer.repo;

import org.hknu.swim_planer.entity.SafetyDutySchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SafetyDutyScheduleRepository extends JpaRepository<SafetyDutySchedule, Long> {

    List<SafetyDutySchedule> findByWorkYearMonth(String workYearMonth);

    List<SafetyDutySchedule> findByWorkYearMonthAndDayOfWeekAndLessonTimeAndSlotIndex(
            String workYearMonth, DayOfWeek dayOfWeek, String lessonTime, Integer slotIndex);

    List<SafetyDutySchedule> findByWorkDateAndMemberId(LocalDate workDate, Long memberId);

    List<SafetyDutySchedule> findByWorkDateAndMemberIsNull(LocalDate workDate);

    Optional<SafetyDutySchedule> findByWorkDateAndLessonTimeAndSlotIndex(
            LocalDate workDate, String lessonTime, Integer slotIndex);

    // [추가된 쿼리] 같은 시간대에 동일 직원이 이미 배정되었는지 확인
    boolean existsByWorkYearMonthAndDayOfWeekAndLessonTimeAndMemberId(
            String workYearMonth, DayOfWeek dayOfWeek, String lessonTime, Long memberId);

    void deleteByWorkYearMonthAndDayOfWeekAndLessonTimeAndSlotIndex(
            String workYearMonth, DayOfWeek dayOfWeek, String lessonTime, Integer slotIndex);
}