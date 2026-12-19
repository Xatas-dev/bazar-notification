package org.bazar.notification.adapter.outbound.push.webpush;

import com.zerodeplibs.webpush.VAPIDKeyPair;
import com.zerodeplibs.webpush.VAPIDKeyPairs;
import com.zerodeplibs.webpush.key.PrivateKeySources;
import com.zerodeplibs.webpush.key.PublicKeySources;
import org.bazar.notification.infrastructure.config.AppProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigInteger;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.security.AlgorithmParameters;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.Signature;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.security.spec.*;
import java.util.Arrays;
import java.util.Base64;
import java.util.concurrent.Executors;

@Configuration(proxyBeanMethods = false)
public class WebPushConfiguration {

    private static final int PRIVATE_KEY_LENGTH = 32;
    private static final int PUBLIC_KEY_LENGTH = 65;
    private static final byte UNCOMPRESSED_POINT = 0x04;

    @Bean
    VAPIDKeyPair vapidKeyPair(AppProperties appProperties) {
        AppProperties.Push.Vapid vapid = appProperties.push().vapid();
        return loadVapidKeyPair(vapid.publicKey(), vapid.privateKey());
    }

    @Bean
    HttpClient webPushHttpClient(AppProperties appProperties) {
        return HttpClient.newBuilder()
                .executor(Executors.newVirtualThreadPerTaskExecutor())
                .connectTimeout(appProperties.push().connectTimeout())
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    static VAPIDKeyPair loadVapidKeyPair(String publicKeyBase64Url, String privateKeyBase64Url) {
        byte[] publicKey = decode(publicKeyBase64Url, "public");
        byte[] privateKey = decode(privateKeyBase64Url, "private");
        if (publicKey.length != PUBLIC_KEY_LENGTH || publicKey[0] != UNCOMPRESSED_POINT) {
            throw new IllegalArgumentException("VAPID public key must be an uncompressed P-256 point of "
                    + PUBLIC_KEY_LENGTH + " bytes");
        }
        if (privateKey.length != PRIVATE_KEY_LENGTH) {
            throw new IllegalArgumentException("VAPID private key must be " + PRIVATE_KEY_LENGTH + " bytes");
        }
        try {
            ECParameterSpec p256 = p256();
            KeyFactory keyFactory = KeyFactory.getInstance("EC");
            ECPrivateKey ecPrivateKey = (ECPrivateKey) keyFactory.generatePrivate(
                    new ECPrivateKeySpec(new BigInteger(1, privateKey), p256));
            ECPublicKey ecPublicKey = (ECPublicKey) keyFactory.generatePublic(new ECPublicKeySpec(new ECPoint(
                    new BigInteger(1, Arrays.copyOfRange(publicKey, 1, 33)),
                    new BigInteger(1, Arrays.copyOfRange(publicKey, 33, 65))), p256));
            ensureSameKeyPair(ecPrivateKey, ecPublicKey);
            return VAPIDKeyPairs.of(PrivateKeySources.ofECPrivateKey(ecPrivateKey),
                    PublicKeySources.ofUncompressedBytes(publicKey));
        } catch (GeneralSecurityException e) {
            throw new IllegalArgumentException("Invalid VAPID key pair", e);
        }
    }

    private static byte[] decode(String base64Url, String kind) {
        try {
            return Base64.getUrlDecoder().decode(base64Url.strip());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("VAPID " + kind + " key is not base64url", e);
        }
    }

    private static ECParameterSpec p256() throws GeneralSecurityException {
        AlgorithmParameters parameters = AlgorithmParameters.getInstance("EC");
        parameters.init(new ECGenParameterSpec("secp256r1"));
        return parameters.getParameterSpec(ECParameterSpec.class);
    }

    private static void ensureSameKeyPair(ECPrivateKey privateKey, ECPublicKey publicKey)
            throws GeneralSecurityException {
        byte[] probe = "vapid-key-pair-check".getBytes(StandardCharsets.US_ASCII);
        Signature signer = Signature.getInstance("SHA256withECDSA");
        signer.initSign(privateKey);
        signer.update(probe);
        byte[] signature = signer.sign();
        Signature verifier = Signature.getInstance("SHA256withECDSA");
        verifier.initVerify(publicKey);
        verifier.update(probe);
        if (!verifier.verify(signature)) {
            throw new IllegalArgumentException("VAPID public key does not match the private key");
        }
    }
}
