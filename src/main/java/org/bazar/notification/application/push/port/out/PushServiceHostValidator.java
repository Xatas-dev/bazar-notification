package org.bazar.notification.application.push.port.out;

public interface PushServiceHostValidator {

    boolean isAllowed(String endpoint);
}
