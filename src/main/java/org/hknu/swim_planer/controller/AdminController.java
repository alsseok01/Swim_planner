package org.hknu.swim_planer.controller;

import lombok.RequiredArgsConstructor;
import org.hknu.swim_planer.DTO.MemberRegisterRequestDto;
import org.hknu.swim_planer.DTO.MemberResponseDto;
import org.hknu.swim_planer.entity.DailyWorkSchedule;
import org.hknu.swim_planer.entity.FixedLesson;
import org.hknu.swim_planer.entity.SafetyDutySchedule;
import org.hknu.swim_planer.repo.FixedLessonRepository;
import org.hknu.swim_planer.service.AdminMemberService;
import org.hknu.swim_planer.service.ScheduleService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminMemberService adminMemberService;
    private final ScheduleService scheduleService;
    private final FixedLessonRepository fixedLessonRepository;

    private void verifyAdmin(String roleHeader, String roleParam) {
        String effectiveRole = (roleHeader != null && !roleHeader.isBlank()) ? roleHeader : roleParam;
        if (!"ADMIN".equalsIgnoreCase(effectiveRole)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "관리자 권한이 있는 사용자만 초과근무 반영이 가능합니다.");
        }
    }

    // 1. 직원 목록 조회
    @GetMapping("/members")
    public ResponseEntity<List<MemberResponseDto>> getAllMembers() {
        List<MemberResponseDto> members = adminMemberService.getAllMembers();
        return ResponseEntity.ok(members);
    }

    // 2. 직원 등록
    @PostMapping("/members")
    public ResponseEntity<MemberResponseDto> registerMember(@RequestBody MemberRegisterRequestDto requestDto) {
        MemberResponseDto responseDto = adminMemberService.registerMember(requestDto);
        return ResponseEntity.ok(responseDto);
    }

    // 3. 특정 직원의 고정 강습 목록 조회
    @GetMapping("/lessons")
    public ResponseEntity<List<FixedLesson>> getMemberLessons(@RequestParam(required = false) Long memberId) {
        if (memberId == null) {
            return ResponseEntity.ok(fixedLessonRepository.findAll());
        }
        List<FixedLesson> lessons = fixedLessonRepository.findByMemberId(memberId);
        return ResponseEntity.ok(lessons);
    }

    // 4. 연가 공백에 대한 초과근무(대강) 배정 (관리자 전용)
    @PostMapping("/assign-substitute")
    public ResponseEntity<DailyWorkSchedule> assignSubstitute(
            @RequestHeader(value = "X-User-Role", required = false) String roleHeader,
            @RequestParam(value = "role", required = false) String roleParam,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate workDate,
            @RequestParam String lessonTime,
            @RequestParam String lessonName,
            @RequestParam Long originalId,
            @RequestParam Long substituteId) {
        verifyAdmin(roleHeader, roleParam);
        DailyWorkSchedule schedule = scheduleService.assignSubstitute(workDate, lessonTime, lessonName, originalId, substituteId);
        return ResponseEntity.ok(schedule);
    }

    // 4-1. 안전근무 빈자리에 대한 초과근무 배정 (관리자 전용)
    @PostMapping("/assign-safety-substitute")
    public ResponseEntity<SafetyDutySchedule> assignSafetySubstitute(
            @RequestHeader(value = "X-User-Role", required = false) String roleHeader,
            @RequestParam(value = "role", required = false) String roleParam,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate workDate,
            @RequestParam String lessonTime,
            @RequestParam Integer slotIndex,
            @RequestParam Long substituteId) {
        verifyAdmin(roleHeader, roleParam);
        SafetyDutySchedule duty = scheduleService.assignSafetySubstitute(workDate, lessonTime, slotIndex, substituteId);
        return ResponseEntity.ok(duty);
    }

    // 5. 연가/공가 신청 승인
    @PatchMapping("/leave/{leaveId}/approve")
    public ResponseEntity<String> approveLeave(
            @RequestHeader(value = "X-User-Role", required = false) String roleHeader,
            @RequestParam(value = "role", required = false) String roleParam,
            @PathVariable Long leaveId) {
        verifyAdmin(roleHeader, roleParam);
        scheduleService.approveLeave(leaveId);
        return ResponseEntity.ok("신청이 승인되었습니다.");
    }

    // 6. 연가/공가 신청 반려
    @PatchMapping("/leave/{leaveId}/reject")
    public ResponseEntity<String> rejectLeave(
            @RequestHeader(value = "X-User-Role", required = false) String roleHeader,
            @RequestParam(value = "role", required = false) String roleParam,
            @PathVariable Long leaveId) {
        verifyAdmin(roleHeader, roleParam);
        scheduleService.rejectLeave(leaveId);
        return ResponseEntity.ok("신청이 반려되었습니다.");
    }

    // 7. 날짜별 빈자리 조회
    @GetMapping("/vacant-slots")
    public ResponseEntity<List<ScheduleService.VacantSlotDto>> getVacantSlots(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate workDate) {
        return ResponseEntity.ok(scheduleService.getVacantSlotsByDate(workDate));
    }

    // 8. 날짜별 초과근무 내역 조회
    @GetMapping("/overtime-schedules")
    public ResponseEntity<List<ScheduleService.OvertimeScheduleDto>> getOvertimeSchedules(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate workDate) {
        return ResponseEntity.ok(scheduleService.getOvertimeSchedulesByDate(workDate));
    }


}