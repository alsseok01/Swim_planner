package org.hknu.swim_planer.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
public class FixedLesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    private String dayOfWeek; // 예: "MONDAY", "TUESDAY" 또는 "월요일"
    private String lessonTime; // 예: "07:00"
    private String lessonName; // 강습명 (예: 초급반 수영)
}