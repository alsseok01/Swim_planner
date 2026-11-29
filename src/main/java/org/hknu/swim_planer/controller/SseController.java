package org.hknu.swim_planer.controller;

import lombok.RequiredArgsConstructor;
import org.hknu.swim_planer.service.SseService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/sse")
@RequiredArgsConstructor
public class SseController {

    private final SseService sseService;

    // 클라이언트가 실시간 알림을 받기 위해 구독하는 엔드포인트
    @GetMapping(value = "/subscribe/{memberId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(@PathVariable Long memberId) {
        return sseService.subscribe(memberId);
    }
}