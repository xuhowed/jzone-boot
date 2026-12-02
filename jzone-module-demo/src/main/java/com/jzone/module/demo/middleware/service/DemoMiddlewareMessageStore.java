package com.jzone.module.demo.middleware.service;

import com.jzone.module.demo.middleware.vo.DemoMqMessageVO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

/**
 * 保存示例消费者最近接收到的消息，便于前端轮询展示。
 */
@Component
public class DemoMiddlewareMessageStore {

    private static final int MAX_SIZE = 50;

    private final LinkedList<DemoMqMessageVO> messages = new LinkedList<>();

    public synchronized void add(DemoMqMessageVO message) {
        messages.addFirst(message);
        while (messages.size() > MAX_SIZE) {
            messages.removeLast();
        }
    }

    public synchronized List<DemoMqMessageVO> latest() {
        return new ArrayList<>(messages).stream()
                .sorted(Comparator.comparing(DemoMqMessageVO::getReceiveTime).reversed())
                .toList();
    }

    public synchronized void clear() {
        messages.clear();
    }
}
