package org.bazar.notification.adapter.outbound.push.persistence;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.push.port.out.PushNotifierPort;
import org.bazar.notification.domain.push.Push;
import org.bazar.notification.domain.shared.DateTimeHelper;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PushNotifierAdapter implements PushNotifierPort {

    private final PushJobEntityRepository pushJobEntityRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void push(Push push) {
        pushJobEntityRepository.insert(push.recipientId(), objectMapper.writeValueAsString(push.body()),
                DateTimeHelper.now());
    }

    @Override
    public void pushAll(List<Push> pushes) {
        if (pushes.isEmpty()) {
            return;
        }
        pushJobEntityRepository.insertAll(
                pushes.stream().map(Push::recipientId).toArray(UUID[]::new),
                pushes.stream().map(push -> objectMapper.writeValueAsString(push.body())).toArray(String[]::new),
                DateTimeHelper.now());
    }
}
