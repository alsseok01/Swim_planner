package org.hknu.swim_planer.DTO;

import lombok.Getter;
import org.hknu.swim_planer.entity.Member;
import org.hknu.swim_planer.entity.Role; // 올바른 엔티티 Role 임포트
import org.hknu.swim_planer.entity.ShiftType;

import java.time.LocalTime;

@Getter
public class MemberResponseDto {
    private Long id;
    private String name;
    private Role role;
    private ShiftType shiftType;
    private LocalTime defaultStartTime;
    private LocalTime defaultEndTime;

    public MemberResponseDto(Member member) {
        this.id = member.getId();
        this.name = member.getName();
        this.role = member.getRole();
        this.shiftType = member.getShiftType();
        this.defaultStartTime = member.getDefaultStartTime();
        this.defaultEndTime = member.getDefaultEndTime();
    }
}