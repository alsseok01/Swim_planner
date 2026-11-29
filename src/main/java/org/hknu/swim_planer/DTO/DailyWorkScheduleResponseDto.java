package org.hknu.swim_planer.DTO;

import lombok.Getter;
import org.hknu.swim_planer.entity.DailyWorkSchedule;
import org.hknu.swim_planer.entity.ScheduleStatus;
import org.hknu.swim_planer.entity.WorkType;

import java.time.LocalDate;

@Getter
public class DailyWorkScheduleResponseDto {
    private Long id;
    private Long originalMemberId;
    private String originalMemberName;
    private Long substituteMemberId;
    private String substituteMemberName;
    private LocalDate workDate;
    private String lessonTime;
    private String lessonName;
    private WorkType workType;

    public DailyWorkScheduleResponseDto(DailyWorkSchedule schedule) {
        this.id = schedule.getId();

        if (schedule.getOriginalMember() != null) {
            this.originalMemberId = schedule.getOriginalMember().getId();
            this.originalMemberName = schedule.getOriginalMember().getName();
        }

        if (schedule.getSubstituteMember() != null) {
            this.substituteMemberId = schedule.getSubstituteMember().getId();
            this.substituteMemberName = schedule.getSubstituteMember().getName();
        }

        this.workDate = schedule.getWorkDate();
        this.lessonTime = schedule.getLessonTime();
        this.lessonName = schedule.getLessonName();
        this.workType = schedule.getWorkType();
    }
}