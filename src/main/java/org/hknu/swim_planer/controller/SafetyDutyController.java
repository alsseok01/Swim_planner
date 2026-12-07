package org.hknu.swim_planer.controller;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.hknu.swim_planer.entity.SafetyDutySchedule;
import org.hknu.swim_planer.service.SafetyDutyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.util.List;

@RestController
@RequestMapping("/api/schedules/safety")
@RequiredArgsConstructor
public class SafetyDutyController {

    private final SafetyDutyService safetyDutyService;

    // 1. 월간 안전근무표 조회
    @GetMapping
    public ResponseEntity<List<SafetyDutySchedule>> getMonthlySafetySchedules(
            @RequestParam String yearMonth) {
        return ResponseEntity.ok(safetyDutyService.getSafetySchedulesByMonth(yearMonth));
    }

    // 2. 월간 안전근무표 특정 칸 드래그 앤 드랍 배정 (1달 일괄 적용) [POST 요청 처리]
    @PostMapping
    public ResponseEntity<List<SafetyDutySchedule>> assignMonthlySafetyDuty(
            @RequestBody MonthlySafetyRequestDto request) {
        List<SafetyDutySchedule> saved = safetyDutyService.assignMonthlySafetyDuty(
                request.getYearMonth(),
                request.getDayOfWeek(),
                request.getLessonTime(),
                request.getSlotIndex(),
                request.getMemberId()
        );
        return ResponseEntity.ok(saved);
    }

    // 3. 특정 칸 배정 취소
    @DeleteMapping
    public ResponseEntity<Void> deleteMonthlySlot(
            @RequestParam String yearMonth,
            @RequestParam DayOfWeek dayOfWeek,
            @RequestParam String lessonTime,
            @RequestParam Integer slotIndex) {
        safetyDutyService.removeMonthlySlot(yearMonth, dayOfWeek, lessonTime, slotIndex);
        return ResponseEntity.ok().build();
    }

    @Getter
    public static class MonthlySafetyRequestDto {
        private String yearMonth;    // "2026-10"
        private DayOfWeek dayOfWeek; // "MONDAY", "TUESDAY", ...
        private String lessonTime;   // "06:00~07:00"
        private Integer slotIndex;   // 1 또는 2
        private Long memberId;
    }
}