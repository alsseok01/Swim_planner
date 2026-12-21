package org.hknu.swim_planer.repo;

import org.hknu.swim_planer.entity.DailyWorkSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DailyWorkScheduleRepository extends JpaRepository<DailyWorkSchedule, Long> {

    // DailyWorkSchedule 엔티티 필드(originalMember, substituteMember, workDate 등)에 맞춘 쿼리 메서드
    List<DailyWorkSchedule> findByOriginalMemberIdAndWorkDate(Long originalMemberId, LocalDate workDate);
    List<DailyWorkSchedule> findBySubstituteMemberIdAndWorkDate(Long substituteMemberId, LocalDate workDate);

    List<DailyWorkSchedule> findByWorkDateBetween(LocalDate startDate, LocalDate endDate);
    boolean existsByWorkDateAndLessonTimeAndOriginalMemberId(LocalDate workDate, String lessonTime, Long originalMemberId);
    List<DailyWorkSchedule> findByWorkDateAndOriginalMemberId(LocalDate workDate, Long originalMemberId);
    // 대강 중복 배정 방지 검증용
    boolean existsByWorkDateAndLessonTimeAndSubstituteMemberId(LocalDate workDate, String lessonTime, Long substituteMemberId);
    List<DailyWorkSchedule> findByMemberIdAndWorkDate(Long memberId, LocalDate date);
}