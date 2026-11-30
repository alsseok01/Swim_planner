package org.hknu.swim_planer.repo;

import org.hknu.swim_planer.entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findAll();

    // 특정 직원이 특정 날짜에 이미 신청했는지 확인하는 메서드
    boolean existsByMemberIdAndLeaveDate(Long memberId, LocalDate leaveDate);
}