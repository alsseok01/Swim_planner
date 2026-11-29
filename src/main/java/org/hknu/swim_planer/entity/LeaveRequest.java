package org.hknu.swim_planer.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Entity
@Getter @Setter
public class LeaveRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    private LocalDate leaveDate; // 신청 날짜

    @Enumerated(EnumType.STRING)
    private LeaveType leaveType; // ANNUAL (연가), OFFICIAL (공가)

    private String lessonTime; // 종일 또는 특정 시간 (예: "07:00")

    @Enumerated(EnumType.STRING)
    private ScheduleStatus status = ScheduleStatus.PENDING; // PENDING(대기), APPROVED(승인)
}