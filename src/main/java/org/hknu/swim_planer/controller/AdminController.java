package org.hknu.swim_planer.controller;

import lombok.RequiredArgsConstructor;
import org.hknu.swim_planer.DTO.MemberRegisterRequestDto;
import org.hknu.swim_planer.DTO.MemberResponseDto;
import org.hknu.swim_planer.entity.DailyWorkSchedule;
import org.hknu.swim_planer.service.AdminMemberService;
import org.hknu.swim_planer.service.ScheduleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminMemberService adminMemberService;
    private final ScheduleService scheduleService;

    // 1. 직원 등록 (오전/오후반 설정 및 고정 수업 포함)
    @PostMapping("/members")
    public ResponseEntity<MemberResponseDto> registerMember(@RequestBody MemberRegisterRequestDto requestDto) {
        MemberResponseDto responseDto = adminMemberService.registerMember(requestDto);
        return ResponseEntity.ok(responseDto);
    }

    // 2. 연가 공백에 대한 초과근무(대강) 배정
    @PostMapping("/assign-substitute")
    public ResponseEntity<DailyWorkSchedule> assignSubstitute(
            @RequestParam LocalDate workDate,
            @RequestParam String lessonTime,
            @RequestParam String lessonName,
            @RequestParam Long originalId,
            @RequestParam Long substituteId) {

        DailyWorkSchedule schedule = scheduleService.assignSubstitute(workDate, lessonTime, lessonName, originalId, substituteId);
        return ResponseEntity.ok(schedule);
    }

    // 3. 연가 신청 승인
    @PatchMapping("/leave/{leaveId}/approve")
    public ResponseEntity<String> approveLeave(@PathVariable Long leaveId) {
        scheduleService.approveLeave(leaveId);
        return ResponseEntity.ok("연가 신청이 승인되었습니다.");
    }
}