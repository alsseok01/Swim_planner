package org.hknu.swim_planer.controller;

import lombok.RequiredArgsConstructor;
import org.hknu.swim_planer.DTO.MemberResponseDto;
import org.hknu.swim_planer.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // 비밀번호 없이 이름으로 즉시 로그인
    @PostMapping("/login")
    public ResponseEntity<MemberResponseDto> login(@RequestParam String name) {
        MemberResponseDto responseDto = authService.login(name);
        return ResponseEntity.ok(responseDto);
    }
}