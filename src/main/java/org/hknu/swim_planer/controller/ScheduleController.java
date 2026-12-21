package org.hknu.swim_planer.controller;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.hknu.swim_planer.entity.LeaveRequest;
import org.hknu.swim_planer.entity.LeaveType;
import org.hknu.swim_planer.service.ScheduleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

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

    // 2. 직원 연가 / 공가 목록 조회 (추가해야 하는 부분)
    /*@GetMapping("/leaves")
    public ResponseEntity<?> getLeaveRequests() {
        return ResponseEntity.ok(scheduleService.getAllLeaveRequests());
    }*/

    @PatchMapping("/leave/{leaveId}/reject")
    public ResponseEntity<String> rejectLeave(@PathVariable Long leaveId) {
        scheduleService.rejectLeave(leaveId);
        return ResponseEntity.ok("연가 신청이 반려되었습니다.");
    }

    // --- 요청 DTO ---
    @Getter
    public static class LeaveRequestDto {
        private Long memberId;
        private LocalDate leaveDate;
        private LeaveType leaveType;
        private String lessonTime; // 종일("ALL") 또는 특정 시간("07:00")
    }

    // 2. 전체 휴가/연공가 신청 내역 조회 (프론트엔드 달력 렌더링용)
    @GetMapping("/leaves")
    public ResponseEntity<List<LeaveResponseDto>> getAllLeaves() {
        List<LeaveRequest> leaves = scheduleService.getAllLeaveRequests();
        List<LeaveResponseDto> responseDtos = leaves.stream()
                .map(LeaveResponseDto::new)
                .toList();
        return ResponseEntity.ok(responseDtos);
    }

    // --- 휴가 응답 전용 DTO (컨트롤러 하단 또는 별도 파일에 추가) ---
    @Getter
    public static class LeaveResponseDto {
        private Long id;
        private Long memberId;
        private String memberName;
        private LocalDate leaveDate;
        private LeaveType leaveType;
        private String lessonTime;
        private String status;

        public LeaveResponseDto(LeaveRequest leave) {
            this.id = leave.getId();
            if (leave.getMember() != null) {
                this.memberId = leave.getMember().getId();
                this.memberName = leave.getMember().getName();
            }
            this.leaveDate = leave.getLeaveDate();
            this.leaveType = leave.getLeaveType();
            this.lessonTime = leave.getLessonTime();
            this.status = leave.getStatus().name();
        }
    }
}