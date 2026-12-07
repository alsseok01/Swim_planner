package org.hknu.swim_planer.repo;

import org.hknu.swim_planer.entity.DailyWorkSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DailyWorkScheduleRepository extends JpaRepository<DailyWorkSchedule, Long> {
<<<<<<< HEAD
    // 직원 ID와 근무 날짜로 안전근무 일정 목록 조회
    List<DailyWorkSchedule> findByMemberIdAndWorkDate(Long memberId, LocalDate workDate);
=======

    // DailyWorkSchedule 엔티티 필드(originalMember, substituteMember, workDate 등)에 맞춘 쿼리 메서드
    List<DailyWorkSchedule> findByOriginalMemberIdAndWorkDate(Long originalMemberId, LocalDate workDate);
    List<DailyWorkSchedule> findBySubstituteMemberIdAndWorkDate(Long substituteMemberId, LocalDate workDate);

    List<DailyWorkSchedule> findByWorkDateBetween(LocalDate startDate, LocalDate endDate);
    boolean existsByWorkDateAndLessonTimeAndOriginalMemberId(LocalDate workDate, String lessonTime, Long originalMemberId);
    List<DailyWorkSchedule> findByWorkDateAndOriginalMemberId(LocalDate workDate, Long originalMemberId);
    // 대강 중복 배정 방지 검증용
    boolean existsByWorkDateAndLessonTimeAndSubstituteMemberId(LocalDate workDate, String lessonTime, Long substituteMemberId);
>>>>>>> 98685c0 (연공가 신청 고도화 1)
}