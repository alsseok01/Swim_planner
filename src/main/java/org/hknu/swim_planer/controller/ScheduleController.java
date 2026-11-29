package org.hknu.swim_planer.controller;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.hknu.swim_planer.entity.LeaveRequest;
import org.hknu.swim_planer.entity.LeaveType;
import org.hknu.swim_planer.entity.DailyWorkSchedule;
import org.hknu.swim_planer.service.ScheduleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    // 1. 직원 연가 / 공가 신청
    @PostMapping("/leave")
    public ResponseEntity<LeaveRequest> registerLeave(@RequestBody LeaveRequestDto request) {
        LeaveRequest leaveRequest = scheduleService.requestLeave(
                request.getMemberId(),
                request.getLeaveDate(),
                request.getLeaveType(),
                request.getLessonTime()
        );
        return ResponseEntity.ok(leaveRequest);
    }

    // --- 요청 DTO ---
    @Getter
    public static class LeaveRequestDto {
        private Long memberId;
        private LocalDate leaveDate;
        private LeaveType leaveType;
        private String lessonTime; // 종일("ALL") 또는 특정 시간("07:00")
    }
}