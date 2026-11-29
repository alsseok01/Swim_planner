package org.hknu.swim_planer.DTO;

import lombok.Getter;
import org.hknu.swim_planer.entity.Role; // 올바른 엔티티 Role 임포트
import org.hknu.swim_planer.entity.ShiftType;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Getter
public class MemberRegisterRequestDto {
    private String name;
    private Role role; // ADMIN, STAFF
    private ShiftType shiftType; // MORNING, AFTERNOON

    // 직원이 담당하는 고정 강습 목록
    private List<FixedLessonDto> fixedLessons;

    @Getter
    public static class FixedLessonDto {
        private DayOfWeek dayOfWeek;
        private String lessonTime; // String 형식으로 통일 (예: "07:00")
        private String lessonName;
    }
}