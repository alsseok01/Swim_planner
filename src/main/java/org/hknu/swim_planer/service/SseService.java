package org.hknu.swim_planer.service;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SseService {

    // 접속한 클라이언트들의 Emitter를 안전하게 관리하는 맵
    private final Map<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

    // 1. 클라이언트 SSE 연결 구독
    public SseEmitter subscribe(Long memberId) {
        // 타임아웃 30분 설정 (30 * 60 * 1000ms)
        SseEmitter emitter = new SseEmitter(1800000L);

        emitters.put(memberId, emitter);

        emitter.onCompletion(() -> emitters.remove(memberId));
        emitter.onTimeout(() -> emitters.remove(memberId));
        emitter.onError((e) -> emitters.remove(memberId));

        // 연결 직후 더미 메시지 전송 (연결 끊김 방지용)
        try {
            emitter.send(SseEmitter.event()
                    .name("connect")
                    .data("Connected successfully! Member ID: " + memberId));
        } catch (IOException e) {
            emitters.remove(memberId);
        }

        return emitter;
    }

    // 2. 스케줄 변경 및 대강 배정 발생 시 전체 클라이언트(또는 특정 대상)에게 실시간 알림 전송
    public void notifyScheduleUpdate(String message) {
        for (Map.Entry<Long, SseEmitter> entry : emitters.entrySet()) {
            try {
                entry.getValue().send(SseEmitter.event()
                        .name("scheduleUpdate")
                        .data(message));
            } catch (IOException e) {
                emitters.remove(entry.getKey());
            }
        }
    }
}