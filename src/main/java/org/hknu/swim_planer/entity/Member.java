package org.hknu.swim_planer.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Entity
@Getter @Setter
@NoArgsConstructor
public class Member {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name; // 비밀번호 없는 이름 로그인용

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role; // ADMIN, STAFF 등

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShiftType shiftType; // MORNING (오전반), AFTERNOON (오후반)

    public LocalTime getDefaultStartTime() {

        return null;
    }
}