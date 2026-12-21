package org.hknu.swim_planer.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Entity
@Getter @Setter
public class DailyWorkSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long memberId;
    private LocalDate workDate; // 날짜
    private String lessonTime;  // 수업 시간 (예: "06:00")
    private String lessonName;  // 수업명

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "original_member_id")
    private Member originalMember; // 원래 담당 강사 (연가 사용)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "substitute_member_id")
    private Member substituteMember; // 초과근무(대강) 들어가는 강사

    @Enumerated(EnumType.STRING)
    private WorkType workType; // REGULAR (정규), OVERTIME (초과근무/대강)
}