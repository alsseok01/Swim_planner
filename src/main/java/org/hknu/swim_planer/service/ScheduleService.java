package org.hknu.swim_planer.service;

import lombok.RequiredArgsConstructor;
import org.hknu.swim_planer.entity.*;
import org.hknu.swim_planer.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional
public class ScheduleService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final DailyWorkScheduleRepository dailyWorkScheduleRepository;
    private final MemberRepository memberRepository;
    private final FixedLessonRepository fixedLessonRepository;
    private final SseService sseService;

    // 1. 직원의 연가 및 공가 신청
    public LeaveRequest requestLeave(Long memberId, LocalDate leaveDate, LeaveType leaveType, String lessonTime) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 직원입니다."));

        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setMember(member);
        leaveRequest.setLeaveDate(leaveDate);
        leaveRequest.setLeaveType(leaveType);
        leaveRequest.setLessonTime(lessonTime); // "ALL" (종일) 또는 특정 시간 ("07:00")
        leaveRequest.setStatus(ScheduleStatus.PENDING); // 대기 상태로 등록

        LeaveRequest saved = leaveRequestRepository.save(leaveRequest);

        // SSE 실시간 전송
        sseService.notifyScheduleUpdate("새로운 연가/공가 신청이 등록되었습니다: " + leaveDate);
        return saved;
    }

    // 2. 관리자의 초과근무(대강) 배정 (중복 체크 검증 포함)
    public DailyWorkSchedule assignSubstitute(LocalDate workDate, String lessonTime, String lessonName, Long originalMemberId, Long substituteMemberId) {
        Member originalMember = memberRepository.findById(originalMemberId)
                .orElseThrow(() -> new IllegalArgumentException("원래 담당 강사를 찾을 수 없습니다."));
        Member substituteMember = memberRepository.findById(substituteMemberId)
                .orElseThrow(() -> new IllegalArgumentException("대강 지정할 강사를 찾을 수 없습니다."));

        // 검증: 대강 지정된 강사가 해당 날짜/시간에 이미 초과근무로 배정되어 있는지 확인
        boolean alreadyAssigned = dailyWorkScheduleRepository.existsByWorkDateAndLessonTimeAndSubstituteMemberId(
                workDate, lessonTime, substituteMemberId
        );
        if (alreadyAssigned) {
            throw new IllegalStateException("해당 강사는 이미 동일한 시간에 다른 대강(초과근무) 일정이 잡혀 있습니다.");
        }

        DailyWorkSchedule schedule = new DailyWorkSchedule();
        schedule.setWorkDate(workDate);
        schedule.setLessonTime(lessonTime);
        schedule.setLessonName(lessonName);
        schedule.setOriginalMember(originalMember);
        schedule.setSubstituteMember(substituteMember);
        schedule.setWorkType(WorkType.OVERTIME);

        DailyWorkSchedule saved = dailyWorkScheduleRepository.save(schedule);

        // SSE 실시간 전송
        sseService.notifyScheduleUpdate("초과근무(대강)가 배정되었습니다: " + workDate + " " + lessonTime);
        return saved;
    }

    // 3. 연가 신청 승인
    public void approveLeave(Long leaveRequestId) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(leaveRequestId)
                .orElseThrow(() -> new IllegalArgumentException("연가 신청 내역을 찾을 수 없습니다."));
        leaveRequest.setStatus(ScheduleStatus.APPROVED);
    }


}

