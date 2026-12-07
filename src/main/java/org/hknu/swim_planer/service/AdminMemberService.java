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

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminMemberService {

    private final MemberRepository memberRepository;
    private final FixedLessonRepository fixedLessonRepository;

    // 1. 직원 등록 (오전/오후반 근무조 설정 포함)
    public MemberResponseDto registerMember(MemberRegisterRequestDto requestDto) {
        if (memberRepository.findByName(requestDto.getName()).isPresent()) {
            throw new IllegalArgumentException("이미 존재하는 직원 이름입니다: " + requestDto.getName());
        }

        Member member = new Member();
        member.setName(requestDto.getName());
        member.setRole(requestDto.getRole());
        member.setShiftType(requestDto.getShiftType()); // MORNING 또는 AFTERNOON

        Member savedMember = memberRepository.save(member);

        // 초기 등록된 고정 수업이 있는 경우 함께 저장
        if (requestDto.getFixedLessons() != null) {
            for (var lessonDto : requestDto.getFixedLessons()) {
                FixedLesson lesson = new FixedLesson();
                lesson.setMember(savedMember);
                if (lessonDto.getDayOfWeek() != null) {
                    lesson.setDayOfWeek(lessonDto.getDayOfWeek().name());
                }
                lesson.setLessonTime(lessonDto.getLessonTime());
                lesson.setLessonName(lessonDto.getLessonName());

                fixedLessonRepository.save(lesson);
            }
        }

        return new MemberResponseDto(savedMember);
    }

    // 2. 전체 직원 목록 조회 (추가된 부분)
    @Transactional(readOnly = true)
    public List<MemberResponseDto> getAllMembers() {
        List<Member> members = memberRepository.findAll();
        return members.stream()
                .map(MemberResponseDto::new)
                .collect(Collectors.toList());
    }
}