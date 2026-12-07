package org.hknu.swim_planer.service;

import lombok.RequiredArgsConstructor;
import org.hknu.swim_planer.entity.*;
import org.hknu.swim_planer.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
<<<<<<< HEAD
import java.util.List;
=======
import java.util.List; // List 임포트 추가
>>>>>>> 98685c0 (연공가 신청 고도화 1)

@Service
@RequiredArgsConstructor
@Transactional
public class ScheduleService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final DailyWorkScheduleRepository dailyWorkScheduleRepository;
    private final MemberRepository memberRepository;
    private final FixedLessonRepository fixedLessonRepository;
    private final SseService sseService;

    public LeaveRequest requestLeave(Long memberId, LocalDate leaveDate, LeaveType leaveType, String lessonTime) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 직원입니다."));

<<<<<<< HEAD
        // [중복 신청 검증] 해당 직원이 이미 해당 날짜에 신청한 내역이 있는지 확인
        boolean alreadyRequested = leaveRequestRepository.existsByMemberIdAndLeaveDate(memberId, leaveDate);
        if (alreadyRequested) {
            throw new IllegalStateException("해당 날짜에는 이미 연가 또는 공가가 신청되어 있습니다. 중복 신청할 수 없습니다.");
=======
        boolean alreadyRequested = leaveRequestRepository.existsByMemberIdAndLeaveDate(memberId, leaveDate);
        if (alreadyRequested) {
            throw new IllegalStateException("해당 날짜에는 이미 연가 또는 공가 신청 내역이 존재합니다.");
>>>>>>> 98685c0 (연공가 신청 고도화 1)
        }

        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setMember(member);
        leaveRequest.setLeaveDate(leaveDate);
        leaveRequest.setLeaveType(leaveType);
        leaveRequest.setLessonTime(lessonTime); // "ALL" 또는 특정 시간
        leaveRequest.setStatus(ScheduleStatus.PENDING); // 대기 상태로 등록

        return leaveRequestRepository.save(leaveRequest);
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
    public void rejectLeave(Long leaveRequestId) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(leaveRequestId)
                .orElseThrow(() -> new IllegalArgumentException("연가 신청 내역을 찾을 수 없습니다."));
        leaveRequest.setStatus(ScheduleStatus.REJECTED);
        sseService.notifyScheduleUpdate("연가 신청이 반려되었습니다.");
    }

<<<<<<< HEAD
    // 4. 전체 휴가 신청 내역 조회
    public List<LeaveRequest> getAllLeaveRequests() {
        return leaveRequestRepository.findAll();
    }
}

=======
    // 4. 전체 연가/공가 목록 조회 (추가된 부분)
    @Transactional(readOnly = true)
    public List<LeaveRequest> getAllLeaveRequests() {
        return leaveRequestRepository.findAll();
    }
}
>>>>>>> 98685c0 (연공가 신청 고도화 1)
