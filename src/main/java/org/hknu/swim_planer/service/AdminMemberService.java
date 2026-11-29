package org.hknu.swim_planer.service;

import lombok.RequiredArgsConstructor;
import org.hknu.swim_planer.DTO.MemberRegisterRequestDto;
import org.hknu.swim_planer.DTO.MemberResponseDto;
import org.hknu.swim_planer.entity.FixedLesson;
import org.hknu.swim_planer.entity.Member;
import org.hknu.swim_planer.repo.FixedLessonRepository;
import org.hknu.swim_planer.repo.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminMemberService {

    private final MemberRepository memberRepository;
    private final FixedLessonRepository fixedLessonRepository;

    // 직원 등록 (오전/오후반 근무조 설정 포함)
    public MemberResponseDto registerMember(MemberRegisterRequestDto requestDto) {
        if (memberRepository.findByName(requestDto.getName()).isPresent()) {
            throw new IllegalArgumentException("이미 존재하는 직원 이름입니다: " + requestDto.getName());
        }

        Member member = new Member();
        member.setName(requestDto.getName());
        member.setRole(requestDto.getRole());
        member.setShiftType(requestDto.getShiftType()); // MORNING 또는 AFTERNOON
        member.setDefaultStartTime(requestDto.getDefaultStartTime());
        member.setDefaultEndTime(requestDto.getDefaultEndTime());

        Member savedMember = memberRepository.save(member);

        // 초기 등록된 고정 수업이 있는 경우 함께 저장
        if (requestDto.getFixedLessons() != null) {
            for (var lessonDto : requestDto.getFixedLessons()) {
                FixedLesson lesson = new FixedLesson();
                lesson.setMember(savedMember);
                // dayOfWeek가 String인 경우 .name()으로 변환
                if (lessonDto.getDayOfWeek() != null) {
                    lesson.setDayOfWeek(lessonDto.getDayOfWeek().name());
                }
                // DTO의 startTime, endTime을 엔티티에 맞게 매핑 (FixedLesson 엔티티 필드명에 맞춰 조정)
                // 만약 FixedLesson에 startTime/endTime 필드가 있다면 아래처럼 연결합니다.
                // lesson.setStartTime(lessonDto.getStartTime());
                // lesson.setEndTime(lessonDto.getEndTime());
                lesson.setLessonName(lessonDto.getLessonName());

                fixedLessonRepository.save(lesson);
            }
        }

        return new MemberResponseDto(savedMember);
    }
}