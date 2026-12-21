package org.hknu.swim_planer.repo;

import org.hknu.swim_planer.entity.LeaveRequest;
import org.hknu.swim_planer.entity.ScheduleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findByMemberIdAndLeaveDate(Long memberId, LocalDate leaveDate);

    List<LeaveRequest> findByLeaveDateAndStatus(LocalDate leaveDate, ScheduleStatus status);

    // 특정 직원이 특정 날짜에 이미 신청한 내역이 있는지 확인
    boolean existsByMemberIdAndLeaveDate(Long memberId, LocalDate leaveDate);
}