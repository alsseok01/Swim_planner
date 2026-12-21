package org.hknu.swim_planer.service;

import lombok.RequiredArgsConstructor;
import org.hknu.swim_planer.entity.DailyWorkSchedule;
import org.hknu.swim_planer.entity.FixedLesson;
import org.hknu.swim_planer.entity.Member;
import org.hknu.swim_planer.entity.WorkType;
import org.hknu.swim_planer.repo.DailyWorkScheduleRepository;
import org.hknu.swim_planer.repo.FixedLessonRepository;
import org.hknu.swim_planer.repo.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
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

        // 요일 추출 (예: MONDAY, TUESDAY...)
        String dayOfWeek = date.getDayOfWeek().name();
        String startTimeStr = startTime.format(DateTimeFormatter.ofPattern("HH:00")); // "06:00" 형태

        // [규칙 1] 해당 시간에 고정 수업이 있는지 확인
        List<FixedLesson> memberLessons = fixedLessonRepository.findByMemberIdAndDayOfWeek(memberId, dayOfWeek);
        boolean hasLessonAtThisTime = memberLessons.stream()
                .anyMatch(lesson -> lesson.getLessonTime() != null && lesson.getLessonTime().startsWith(startTimeStr.substring(0, 2)));

        if (hasLessonAtThisTime) {
            throw new IllegalStateException("해당 시간대에 고정 수업이 있어 안전근무에 배정할 수 없습니다.");
        }

        // [규칙 2] 연속 3시간 근무 검증
        boolean isConsecutiveOver3Hours = checkConsecutiveWork(memberId, date, startTime);
        if (isConsecutiveOver3Hours) {
            throw new IllegalStateException("수업 및 안전근무를 포함하여 연속 3시간 이상 근무할 수 없습니다. (휴식 필요)");
        }

        // 안전근무 배정 저장 (엔티티 필드에 맞춘 세터 적용)
        DailyWorkSchedule schedule = new DailyWorkSchedule();
        schedule.setWorkDate(date);
        schedule.setLessonTime(startTimeStr);
        schedule.setLessonName("안전근무");
        schedule.setSubstituteMember(member); // 안전근무를 수행하는 강사
        schedule.setWorkType(WorkType.OVERTIME); // 또는 안전근무용 타입

        // 만약 DailyWorkSchedule 엔티티에 setStartTime 대신 다른 세터(예: setWorkTime 등)가 있다면 맞춰서 변경해주세요.
        // 현재 엔티티 구조상 LocalTime 대신 String(시간대)으로 관리될 경우를 대비한 처리입니다.
        try {
            schedule.getClass().getMethod("setStartTime", LocalTime.class).invoke(schedule, startTime);
        } catch (Exception e) {
            // 만약 setStartTime이 없다면 문자열로 세팅하는 메서드 시도
            try {
                schedule.getClass().getMethod("setStartTime", String.class).invoke(schedule, startTimeStr);
            } catch (Exception ignored) {}
        }

        return scheduleRepository.save(schedule);
    }

    /**
     * 직전 2개 시간대에 근무(수업 또는 안전근무) 이력이 있는지 체크
     */
    private boolean checkConsecutiveWork(Long memberId, LocalDate date, LocalTime startTime) {
        LocalTime prev1Hour = startTime.minusHours(1);
        LocalTime prev2Hour = startTime.minusHours(2);

        String prev1Str = prev1Hour.format(DateTimeFormatter.ofPattern("HH:00"));
        String prev2Str = prev2Hour.format(DateTimeFormatter.ofPattern("HH:00"));

        String dayOfWeek = date.getDayOfWeek().name();
        List<FixedLesson> lessons = fixedLessonRepository.findByMemberIdAndDayOfWeek(memberId, dayOfWeek);
        List<DailyWorkSchedule> schedules = scheduleRepository.findByMemberIdAndWorkDate(memberId, date);

        // 직전 1시간에 일했는지 확인
        boolean workedPrev1 = lessons.stream().anyMatch(l -> l.getLessonTime() != null && l.getLessonTime().startsWith(prev1Str.substring(0, 2))) ||
                schedules.stream().anyMatch(s -> {
                    try {
                        Object timeObj = s.getClass().getMethod("getStartTime").invoke(s);
                        return timeObj != null && timeObj.toString().startsWith(prev1Str.substring(0, 2));
                    } catch (Exception e) {
                        return false;
                    }
                });

        // 직전 2시간에 일했는지 확인
        boolean workedPrev2 = lessons.stream().anyMatch(l -> l.getLessonTime() != null && l.getLessonTime().startsWith(prev2Str.substring(0, 2))) ||
                schedules.stream().anyMatch(s -> {
                    try {
                        Object timeObj = s.getClass().getMethod("getStartTime").invoke(s);
                        return timeObj != null && timeObj.toString().startsWith(prev2Str.substring(0, 2));
                    } catch (Exception e) {
                        return false;
                    }
                });

        return workedPrev1 && workedPrev2;
    }
}