package org.bazar.notification.application.push.port.out;

public interface PushUrlResolverPort {

    String spaceUrl(long spaceId);

    String spacesUrl();

    String chatMessageUrl(long spaceId);
}
