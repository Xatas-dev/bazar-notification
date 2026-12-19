package org.bazar.notification.adapter.outbound.push.webpush;

import com.zerodeplibs.webpush.PushSubscription;
import com.zerodeplibs.webpush.VAPIDKeyPair;
import com.zerodeplibs.webpush.httpclient.PreparerBuilder;
import com.zerodeplibs.webpush.httpclient.StandardHttpClientRequestPreparer;
import lombok.RequiredArgsConstructor;
import org.bazar.notification.application.push.port.out.PushSendResult;
import org.bazar.notification.application.push.port.out.PushSenderPort;
import org.bazar.notification.application.push.port.out.TargetedPush;
import org.bazar.notification.domain.push.PushBody;
import org.bazar.notification.domain.push.PushTarget;
import org.bazar.notification.infrastructure.config.AppProperties;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class WebPushSenderAdapter implements PushSenderPort {

    private static final Pattern TOPIC = Pattern.compile("[A-Za-z0-9_-]{1,32}");
    private static final int MAX_REASON_LENGTH = 300;

    private final VAPIDKeyPair vapidKeyPair;
    private final HttpClient webPushHttpClient;
    private final ObjectMapper objectMapper;
    private final AppProperties appProperties;

    @Override
    public List<PushSendResult> send(List<TargetedPush> pushes) {
        List<CompletableFuture<PushSendResult>> futures = pushes.stream()
                .map(targeted -> sendAsync(targeted.target(), targeted.body()))
                .toList();
        return futures.stream().map(CompletableFuture::join).toList();
    }

    private CompletableFuture<PushSendResult> sendAsync(PushTarget target, PushBody body) {
        CompletableFuture<HttpResponse<String>> response;
        try {
            response = webPushHttpClient.sendAsync(buildRequest(target, body), HttpResponse.BodyHandlers.ofString());
        } catch (RuntimeException e) {
            response = CompletableFuture.failedFuture(e);
        }
        return response
                .thenApply(r -> classify(target, r))
                .exceptionally(error -> new PushSendResult.Failed(target, 0, describe(error)));
    }

    private static String describe(Throwable error) {
        Throwable cause = error instanceof CompletionException && error.getCause() != null ? error.getCause() : error;
        return abbreviate(cause.toString());
    }

    private HttpRequest buildRequest(PushTarget target, PushBody body) {
        PushSubscription.Keys keys = new PushSubscription.Keys();
        keys.setP256dh(target.p256dh());
        keys.setAuth(target.auth());
        PushSubscription subscription = new PushSubscription();
        subscription.setEndpoint(target.endpoint());
        subscription.setKeys(keys);

        AppProperties.Push config = appProperties.push();
        PreparerBuilder<StandardHttpClientRequestPreparer> builder = StandardHttpClientRequestPreparer.getBuilder()
                .pushSubscription(subscription)
                .vapidJWTSubject(config.vapid().subject())
                .vapidJWTExpiresAfter((int) config.vapid().jwtExpiresAfter().toSeconds(), TimeUnit.SECONDS)
                .pushMessage(objectMapper.writeValueAsBytes(body))
                .ttl(config.ttl().toSeconds(), TimeUnit.SECONDS)
                .urgencyNormal();
        if (body.tag() != null && TOPIC.matcher(body.tag()).matches()) {
            builder.topic(body.tag());
        }
        return builder.build(vapidKeyPair)
                .toRequestBuilder()
                .timeout(config.requestTimeout())
                .build();
    }

    private static PushSendResult classify(PushTarget target, HttpResponse<String> response) {
        int status = response.statusCode();
        if (status >= 200 && status < 300) {
            return new PushSendResult.Delivered(target);
        }
        if (status == 404 || status == 410) {
            return new PushSendResult.SubscriptionGone(target, status);
        }
        return new PushSendResult.Failed(target, status, abbreviate(response.body()));
    }

    private static String abbreviate(String text) {
        if (text == null) {
            return "";
        }
        String oneLine = text.strip().replaceAll("\\s+", " ");
        return oneLine.length() <= MAX_REASON_LENGTH ? oneLine : oneLine.substring(0, MAX_REASON_LENGTH) + "…";
    }
}
