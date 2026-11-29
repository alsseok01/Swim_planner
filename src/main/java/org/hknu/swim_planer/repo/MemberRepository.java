package org.hknu.swim_planer.repo;

import org.hknu.swim_planer.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    // 존재하지 않는 leaveDate 관련 메서드 제거 및 Optional<Object>를 Optional<Member>로 수정
    Optional<Member> findByName(String name);
}