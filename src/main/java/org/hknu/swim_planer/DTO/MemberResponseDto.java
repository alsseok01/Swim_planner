package org.hknu.swim_planer.DTO;

import lombok.Getter;
import org.hknu.swim_planer.entity.Member;
import org.hknu.swim_planer.entity.Role;
import org.hknu.swim_planer.entity.ShiftType;

@Getter
public class MemberResponseDto {
    private Long id;
    private String name;
    private Role role;
    private ShiftType shiftType;

    public MemberResponseDto(Member member) {
        this.id = member.getId();
        this.name = member.getName();
        this.role = member.getRole();
        this.shiftType = member.getShiftType();
    }
}