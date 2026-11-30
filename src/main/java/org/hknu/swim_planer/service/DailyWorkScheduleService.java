package org.hknu.swim_planer.service;

import lombok.RequiredArgsConstructor;
import org.hknu.swim_planer.entity.DailyWorkSchedule;
import org.hknu.swim_planer.entity.FixedLesson;
import org.hknu.swim_planer.entity.Member;
import org.hknu.swim_planer.repo.DailyWorkScheduleRepository;
import org.hknu.swim_planer.repo.FixedLessonRepository;
import org.hknu.swim_planer.repo.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DailyWorkScheduleService {

    private final DailyWorkScheduleRepository scheduleRepository;
    private final FixedLessonRepository fixedLessonRepository;
    private final MemberRepository memberRepository;

    @Transactional
    public DailyWorkSchedule assignSafetyGuard(Long memberId, LocalDate date, LocalTime startTime) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 직원입니다."));

        // [규칙 1] 해당 시간에 고정 수업이 있는지 확인
        // 요일 추출 (예: MONDAY, TUESDAY...)
        String dayOfWeek = date.getDayOfWeek().name();

        List<FixedLesson> memberLessons = fixedLessonRepository.findByMemberIdAndDayOfWeek(memberId, dayOfWeek);
        boolean hasLessonAtThisTime = memberLessons.stream()
                .anyMatch(lesson -> lesson.getLessonTime().equals(startTime));

        if (hasLessonAtThisTime) {
            throw new IllegalStateException("해당 시간대에 고정 수업이 있어 안전근무에 배정할 수 없습니다.");
        }

        // [규칙 2] 연속 3시간 근무 검증 (직전 2시간 동안 수업 또는 안전근무가 있었는지 확인)
        boolean isConsecutiveOver3Hours = checkConsecutiveWork(memberId, date, startTime);
        if (isConsecutiveOver3Hours) {
            throw new IllegalStateException("수업 및 안전근무를 포함하여 연속 3시간 이상 근무할 수 없습니다. (휴식 필요)");
        }

        // 제약 조건을 모두 통과하면 안전근무 배정 저장
        DailyWorkSchedule schedule = new DailyWorkSchedule();
        schedule.setMember(member);
        schedule.setWorkDate(date);
        schedule.setStartTime(startTime);
        // 필요시 종료 시간 설정 (예: 1시간 단위 -> startTime.plusHours(1))

        return scheduleRepository.save(schedule);
    }

    /**
     * 직전 2개 시간대(예: 2시간 연속 근무 상태)에 근무(수업 또는 안전근무) 이력이 있는지 체크
     */
    private boolean checkConsecutiveWork(Long memberId, LocalDate date, LocalTime startTime) {
        LocalTime prev1Hour = startTime.minusHours(1);
        LocalTime prev2Hour = startTime.minusHours(2);

        String dayOfWeek = date.getDayOfWeek().name();
        List<FixedLesson> lessons = fixedLessonRepository.findByMemberIdAndDayOfWeek(memberId, dayOfWeek);
        List<DailyWorkSchedule> schedules = scheduleRepository.findByMemberIdAndWorkDate(memberId, date);

        // 직전 1시간에 일했는지
        boolean workedPrev1 = lessons.stream().anyMatch(l -> l.getLessonTime().equals(prev1Hour)) ||
                schedules.stream().anyMatch(s -> s.getStartTime().equals(prev1Hour));

        // 직전 2시간에 일했는지
        boolean workedPrev2 = lessons.stream().anyMatch(l -> l.getLessonTime().equals(prev2Hour)) ||
                schedules.stream().anyMatch(s -> s.getStartTime().equals(prev2Hour));

        // 만약 직전 1시간과 직전 2시간 모두 일했다면 이번 시간까지 합쳐서 3시간 연속이 됨
        return workedPrev1 && workedPrev2;
    }
}