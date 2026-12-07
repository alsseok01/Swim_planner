package org.hknu.swim_planer.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.DayOfWeek;
import java.time.LocalDate;

@Entity
@Getter
@Setter
public class SafetyDutySchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String workYearMonth;         // 적용 연월 (예: "2026-10")
    private LocalDate workDate;       // 실제 적용 날짜 (1달 치 일괄 생성 시 각 날짜)

    @Enumerated(EnumType.STRING)
    private DayOfWeek dayOfWeek;      // 요일 (MONDAY ~ FRIDAY)

    private String lessonTime;        // 시간대 (예: "06:00~07:00")
    private Integer slotIndex;        // 요일 내 칸 위치 (1: 왼쪽 칸, 2: 오른쪽 칸)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;            // 배정된 직원
}