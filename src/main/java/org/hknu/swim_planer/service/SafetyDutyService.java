package org.hknu.swim_planer.service;

import lombok.RequiredArgsConstructor;
import org.hknu.swim_planer.entity.*;
import org.hknu.swim_planer.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

@Service
@RequiredArgsConstructor
@Transactional
public class SafetyDutyService {

    private final SafetyDutyScheduleRepository safetyDutyRepository;
    private final MemberRepository memberRepository;
    private final DailyWorkScheduleRepository dailyWorkScheduleRepository;
    private final FixedLessonRepository fixedLessonRepository; // 고정 강습 카운팅용 추가
    private final SseService sseService;

    public List<SafetyDutySchedule> assignMonthlySafetyDuty(
            String workYearMonth, DayOfWeek dayOfWeek, String lessonTime, Integer slotIndex, Long memberId) {

        if ("12:00~13:00".equals(lessonTime)) {
            throw new IllegalArgumentException("12:00~13:00은 휴게 시간으로 안전근무를 배정할 수 없습니다.");
        }

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 직원입니다."));

        // 동일 시간대(칸) 중복 배정 방지
        boolean alreadyInThisSlot = safetyDutyRepository.existsByWorkYearMonthAndDayOfWeekAndLessonTimeAndMemberId(
                workYearMonth, dayOfWeek, lessonTime, memberId
        );
        if (alreadyInThisSlot) {
            throw new IllegalStateException("해당 직원은 이미 이 시간대의 다른 슬롯에 배정되어 있습니다.");
        }

        YearMonth ym = YearMonth.parse(workYearMonth);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        List<LocalDate> targetDates = new ArrayList<>();
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            if (date.getDayOfWeek() == dayOfWeek) {
                targetDates.add(date);
            }
        }

        // 기존 칸 배정 삭제 후 재등록
        safetyDutyRepository.deleteByWorkYearMonthAndDayOfWeekAndLessonTimeAndSlotIndex(
                workYearMonth, dayOfWeek, lessonTime, slotIndex);

        String startHourOnly = lessonTime.split("~")[0];

        List<SafetyDutySchedule> savedList = new ArrayList<>();
        for (LocalDate targetDate : targetDates) {
            // 1. 해당 시간에 본인 강습(DailyWorkSchedule)이 있는지 확인
            boolean hasLesson = dailyWorkScheduleRepository.existsByWorkDateAndLessonTimeAndOriginalMemberId(
                    targetDate, startHourOnly, memberId);

            // 고정 강습(FixedLesson)도 함께 체크
            String dayOfWeekStr = targetDate.getDayOfWeek().name();
            boolean hasFixedLesson = fixedLessonRepository.findByMemberId(memberId).stream()
                    .anyMatch(fl -> fl.getDayOfWeek() != null &&
                            fl.getDayOfWeek().equalsIgnoreCase(dayOfWeekStr) &&
                            fl.getLessonTime() != null &&
                            fl.getLessonTime().startsWith(startHourOnly));

            if (hasLesson || hasFixedLesson) {
                throw new IllegalStateException(targetDate + " (" + lessonTime + ")에 해당 강사의 강습이 있어 안전근무를 배정할 수 없습니다.");
            }

            // 2. 연속 3시간 근무 초과 제한 검증 (강습 + 안전근무 포함 시간순 연속성 체크)
            validateConsecutiveWorkLimit(memberId, targetDate, startHourOnly);

            SafetyDutySchedule duty = new SafetyDutySchedule();
            duty.setWorkYearMonth(workYearMonth);
            duty.setWorkDate(targetDate);
            duty.setDayOfWeek(dayOfWeek);
            duty.setLessonTime(lessonTime);
            duty.setSlotIndex(slotIndex);
            duty.setMember(member);

            savedList.add(safetyDutyRepository.save(duty));
        }

        sseService.notifyScheduleUpdate(workYearMonth + " 안전근무표가 업데이트되었습니다.");
        return savedList;
    }

    /**
     * 고정 강습(FixedLesson), 일일 근무(DailyWorkSchedule), 안전근무(SafetyDutySchedule)를
     * 모두 포함하여 시간 순서상 연속 3시간을 초과하는지 검증하는 로직
     */
    private void validateConsecutiveWorkLimit(Long memberId, LocalDate workDate, String targetHourStr) {
        int targetHour = Integer.parseInt(targetHourStr.split(":")[0]);

        TreeSet<Integer> workHours = new TreeSet<>();

        // 1. 기존 안전근무 시간 수집
        List<SafetyDutySchedule> existingSafeties = safetyDutyRepository.findByWorkDateAndMemberId(workDate, memberId);
        for (SafetyDutySchedule s : existingSafeties) {
            String timeVal = s.getLessonTime();
            if (timeVal != null) {
                String hStr = timeVal.split("~")[0].split(":")[0];
                workHours.add(Integer.parseInt(hStr));
            }
        }

        // 2. DailyWorkSchedule 시간 수집
        List<DailyWorkSchedule> existingWorks = dailyWorkScheduleRepository.findByWorkDateAndOriginalMemberId(workDate, memberId);
        for (DailyWorkSchedule w : existingWorks) {
            String timeVal = w.getLessonTime();
            if (timeVal != null) {
                if (timeVal.contains("~")) timeVal = timeVal.split("~")[0];
                if (timeVal.contains(":")) {
                    String hStr = timeVal.split(":")[0];
                    workHours.add(Integer.parseInt(hStr));
                }
            }
        }

        // 3. FixedLesson (요일별 고정 강습 / 하이라이트된 강습) 시간 수집
        String dayOfWeekStr = workDate.getDayOfWeek().name();
        List<FixedLesson> fixedLessons = fixedLessonRepository.findByMemberId(memberId);
        for (FixedLesson fl : fixedLessons) {
            if (fl.getDayOfWeek() != null && fl.getDayOfWeek().equalsIgnoreCase(dayOfWeekStr)) {
                String timeVal = fl.getLessonTime();
                if (timeVal != null) {
                    if (timeVal.contains("~")) timeVal = timeVal.split("~")[0];
                    if (timeVal.contains(":")) {
                        String hStr = timeVal.split(":")[0];
                        workHours.add(Integer.parseInt(hStr));
                    }
                }
            }
        }

        // 이번에 배정하려는 시간 추가
        workHours.add(targetHour);

        // targetHour를 포함하는 연속된 근무 시간의 최대 길이 계산
        int maxConsecutive = 1;

        int current = targetHour - 1;
        while (workHours.contains(current)) {
            maxConsecutive++;
            current--;
        }

        current = targetHour + 1;
        while (workHours.contains(current)) {
            maxConsecutive++;
            current++;
        }

        // 연속 근무가 3시간을 초과(4시간 이상)하면 차단
        if (maxConsecutive > 3) {
            throw new IllegalStateException("강습 및 안전근무를 포함하여 연속 3시간을 초과하여 근무할 수 없습니다. (현재 연속 " + maxConsecutive + "시간 발생)");
        }
    }

    @Transactional(readOnly = true)
    public List<SafetyDutySchedule> getSafetySchedulesByMonth(String workYearMonth) {
        return safetyDutyRepository.findByWorkYearMonth(workYearMonth);
    }

    public void removeMonthlySlot(String workYearMonth, DayOfWeek dayOfWeek, String lessonTime, Integer slotIndex) {
        safetyDutyRepository.deleteByWorkYearMonthAndDayOfWeekAndLessonTimeAndSlotIndex(
                workYearMonth, dayOfWeek, lessonTime, slotIndex);
        sseService.notifyScheduleUpdate("안전근무 칸이 비워졌습니다.");
    }
}