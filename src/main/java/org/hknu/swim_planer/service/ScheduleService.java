package org.hknu.swim_planer.service;

import lombok.RequiredArgsConstructor;
import org.hknu.swim_planer.entity.*;
import org.hknu.swim_planer.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ScheduleService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final DailyWorkScheduleRepository dailyWorkScheduleRepository;
    private final MemberRepository memberRepository;
    private final FixedLessonRepository fixedLessonRepository;
    private final SafetyDutyScheduleRepository safetyDutyScheduleRepository;
    private final SseService sseService;

    public record VacantSlotDto(
            String slotType,          // "LESSON" 또는 "SAFETY_DUTY"
            LocalDate workDate,
            String lessonTime,
            String lessonName,
            Integer slotIndex,
            Long originalMemberId,
            String originalMemberName,
            ShiftType originalShiftType
    ) {}

    public record OvertimeScheduleDto(
            Long id,
            LocalDate workDate,
            String lessonTime,
            String lessonName,
            Long originalMemberId,
            String originalMemberName,
            Long substituteMemberId,
            String substituteMemberName
    ) {}

    public LeaveRequest requestLeave(Long memberId, LocalDate leaveDate, LeaveType leaveType, String lessonTime) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 직원입니다."));

        boolean alreadyRequested = leaveRequestRepository.existsByMemberIdAndLeaveDate(memberId, leaveDate);
        if (alreadyRequested) {
            throw new IllegalStateException("해당 날짜에는 이미 연가 또는 공가 신청 내역이 존재합니다.");
        }

        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setMember(member);
        leaveRequest.setLeaveDate(leaveDate);
        leaveRequest.setLeaveType(leaveType);
        leaveRequest.setLessonTime(lessonTime); // "ALL" 또는 특정 시간
        leaveRequest.setStatus(ScheduleStatus.PENDING); // 대기 상태로 등록

        return leaveRequestRepository.save(leaveRequest);
    }

    // 2. 관리자의 강습 초과근무(대강) 배정 (중복 체크 검증 포함)
    public DailyWorkSchedule assignSubstitute(LocalDate workDate, String lessonTime, String lessonName, Long originalMemberId, Long substituteMemberId) {
        Member originalMember = memberRepository.findById(originalMemberId)
                .orElseThrow(() -> new IllegalArgumentException("원래 담당 강사를 찾을 수 없습니다."));
        Member substituteMember = memberRepository.findById(substituteMemberId)
                .orElseThrow(() -> new IllegalArgumentException("대강 지정할 강사를 찾을 수 없습니다."));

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

        sseService.notifyScheduleUpdate("초과근무(대강)가 배정되었습니다: " + workDate + " " + lessonTime);
        return saved;
    }

    // 2-1. 안전근무 빈자리에 대체 직원 초과근무 배정
    public SafetyDutySchedule assignSafetySubstitute(LocalDate workDate, String lessonTime, Integer slotIndex, Long substituteMemberId) {
        Member substituteMember = memberRepository.findById(substituteMemberId)
                .orElseThrow(() -> new IllegalArgumentException("대체 직원을 찾을 수 없습니다."));

        SafetyDutySchedule duty = safetyDutyScheduleRepository.findByWorkDateAndLessonTimeAndSlotIndex(workDate, lessonTime, slotIndex)
                .orElseThrow(() -> new IllegalArgumentException("해당 안전근무 슬롯을 찾을 수 없습니다."));

        boolean alreadyAssigned = dailyWorkScheduleRepository.existsByWorkDateAndLessonTimeAndSubstituteMemberId(
                workDate, lessonTime, substituteMemberId
        );
        if (alreadyAssigned) {
            throw new IllegalStateException("해당 직원은 이미 동일한 시간에 다른 초과근무 일정이 잡혀 있습니다.");
        }

        duty.setMember(substituteMember);
        if (duty.getWorkDate() == null) {
            duty.setWorkDate(workDate);
        }
        if (duty.getWorkYearMonth() == null) {
            duty.setWorkYearMonth(workDate.format(DateTimeFormatter.ofPattern("yyyy-MM")));
        }
        if (duty.getDayOfWeek() == null) {
            duty.setDayOfWeek(workDate.getDayOfWeek());
        }
        SafetyDutySchedule savedDuty = safetyDutyScheduleRepository.save(duty);

        DailyWorkSchedule overtimeSchedule = new DailyWorkSchedule();
        overtimeSchedule.setWorkDate(workDate);
        overtimeSchedule.setLessonTime(lessonTime);
        overtimeSchedule.setLessonName("안전근무");
        overtimeSchedule.setSubstituteMember(substituteMember);
        overtimeSchedule.setWorkType(WorkType.OVERTIME);
        dailyWorkScheduleRepository.save(overtimeSchedule);

        sseService.notifyScheduleUpdate("안전근무 초과근무가 배정되었습니다: " + workDate + " " + lessonTime);
        return savedDuty;
    }

    // 2-2. 특정 날짜의 초과근무(OVERTIME) 배정 내역 조회
    @Transactional(readOnly = true)
    public List<OvertimeScheduleDto> getOvertimeSchedulesByDate(LocalDate workDate) {
        List<DailyWorkSchedule> allSchedules = dailyWorkScheduleRepository.findAll();
        List<OvertimeScheduleDto> result = new ArrayList<>();

        for (DailyWorkSchedule s : allSchedules) {
            if (workDate.equals(s.getWorkDate()) && s.getWorkType() == WorkType.OVERTIME) {
                result.add(new OvertimeScheduleDto(
                        s.getId(),
                        s.getWorkDate(),
                        s.getLessonTime(),
                        s.getLessonName(),
                        s.getOriginalMember() != null ? s.getOriginalMember().getId() : null,
                        s.getOriginalMember() != null ? s.getOriginalMember().getName() : null,
                        s.getSubstituteMember() != null ? s.getSubstituteMember().getId() : null,
                        s.getSubstituteMember() != null ? s.getSubstituteMember().getName() : null
                ));
            }
        }
        return result;
    }

    // 3. 연가/공가 신청 승인
    public void approveLeave(Long leaveRequestId) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(leaveRequestId)
                .orElseThrow(() -> new IllegalArgumentException("연가/공가 신청 내역을 찾을 수 없습니다."));
        leaveRequest.setStatus(ScheduleStatus.APPROVED);

        List<SafetyDutySchedule> duties = safetyDutyScheduleRepository.findByWorkDateAndMemberId(
                leaveRequest.getLeaveDate(), leaveRequest.getMember().getId());

        for (SafetyDutySchedule duty : duties) {
            if ("ALL".equalsIgnoreCase(leaveRequest.getLessonTime())
                    || isSameTimeSlot(duty.getLessonTime(), leaveRequest.getLessonTime())) {
                duty.setMember(null);
                safetyDutyScheduleRepository.save(duty);
            }
        }

        sseService.notifyScheduleUpdate(leaveRequest.getLeaveDate() + " 연공가 승인으로 빈자리가 발생했습니다.");
    }

    // 3-1. 연가/공가 신청 반려
    public void rejectLeave(Long leaveRequestId) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(leaveRequestId)
                .orElseThrow(() -> new IllegalArgumentException("연가/공가 신청 내역을 찾을 수 없습니다."));
        leaveRequest.setStatus(ScheduleStatus.REJECTED);
        sseService.notifyScheduleUpdate("연가/공가 신청이 반려되었습니다.");
    }

    // 4. 특정 날짜의 연공가 승인으로 발생한 빈자리(강습 + 안전근무) 조회
    @Transactional(readOnly = true)
    public List<VacantSlotDto> getVacantSlotsByDate(LocalDate workDate) {
        List<VacantSlotDto> vacantSlots = new ArrayList<>();
        List<LeaveRequest> approvedLeaves = leaveRequestRepository.findByLeaveDateAndStatus(
                workDate, ScheduleStatus.APPROVED);

        String dayOfWeekStr = workDate.getDayOfWeek().name();

        for (LeaveRequest leave : approvedLeaves) {
            Member absentMember = leave.getMember();
            boolean isAllDay = "ALL".equalsIgnoreCase(leave.getLessonTime());

            // 1) 고정 강습 중 아직 대강 배정이 안 된 빈자리
            List<FixedLesson> fixedLessons = fixedLessonRepository.findByMemberIdAndDayOfWeek(
                    absentMember.getId(), dayOfWeekStr);
            for (FixedLesson fl : fixedLessons) {
                if (isAllDay || isSameTimeSlot(fl.getLessonTime(), leave.getLessonTime())) {
                    boolean alreadyCovered = dailyWorkScheduleRepository.existsByWorkDateAndLessonTimeAndOriginalMemberId(
                            workDate, fl.getLessonTime(), absentMember.getId());
                    if (!alreadyCovered) {
                        vacantSlots.add(new VacantSlotDto(
                                "LESSON",
                                workDate,
                                fl.getLessonTime(),
                                fl.getLessonName(),
                                null,
                                absentMember.getId(),
                                absentMember.getName(),
                                absentMember.getShiftType()
                        ));
                    }
                }
            }

            // 2) 비워진 안전근무 슬롯
            List<SafetyDutySchedule> unassignedDuties = safetyDutyScheduleRepository.findByWorkDateAndMemberIsNull(workDate);
            for (SafetyDutySchedule duty : unassignedDuties) {
                if (isAllDay || isSameTimeSlot(duty.getLessonTime(), leave.getLessonTime())) {
                    vacantSlots.add(new VacantSlotDto(
                            "SAFETY_DUTY",
                            workDate,
                            duty.getLessonTime(),
                            "안전근무",
                            duty.getSlotIndex(),
                            absentMember.getId(),
                            absentMember.getName(),
                            absentMember.getShiftType()
                    ));
                }
            }
        }

        return vacantSlots;
    }

    // 5. 전체 연가/공가 목록 조회
    @Transactional(readOnly = true)
    public List<LeaveRequest> getAllLeaveRequests() {
        return leaveRequestRepository.findAll();
    }

    private boolean isSameTimeSlot(String slotTime, String leaveTime) {
        if (slotTime == null || leaveTime == null) {
            return false;
        }
        String slotHour = slotTime.split("~")[0].trim().split(":")[0];
        String leaveHour = leaveTime.split("~")[0].trim().split(":")[0];
        return slotHour.equals(leaveHour);
    }
}