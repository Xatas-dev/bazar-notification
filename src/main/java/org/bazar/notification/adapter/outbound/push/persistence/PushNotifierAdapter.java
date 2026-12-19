package org.bazar.notification.adapter.outbound.push.persistence;

import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.push.port.out.PushNotifierPort;
import org.bazar.notification.domain.push.Push;
import org.bazar.notification.domain.shared.DateTimeHelper;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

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
}
