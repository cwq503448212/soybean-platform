package com.soybean.server.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * 无状态 token 工具：payload(base64url) + "." + HmacSHA256 签名(base64url)
 *
 * <p>不依赖 Redis、不引入 JWT 依赖，服务重启后已签发的 token 依然有效</p>
 */
@Component
public class TokenUtil {

    private static final String TYPE_ACCESS = "access";

    private static final String TYPE_REFRESH = "refresh";

    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private final String secret;

    private final long accessTtlMillis;

    private final long refreshTtlMillis;

    private final Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();

    private final Base64.Decoder decoder = Base64.getUrlDecoder();

    public TokenUtil(@Value("${soybean.token.secret}") String secret,
                     @Value("${soybean.token.access-ttl-minutes:120}") long accessTtlMinutes,
                     @Value("${soybean.token.refresh-ttl-days:7}") long refreshTtlDays) {
        this.secret = secret;
        this.accessTtlMillis = accessTtlMinutes * 60L * 1000L;
        this.refreshTtlMillis = refreshTtlDays * 24L * 60L * 60L * 1000L;
    }

    public String createAccessToken(Long userId, String userName) {
        return createToken(userId, userName, TYPE_ACCESS, accessTtlMillis);
    }

    public String createRefreshToken(Long userId, String userName) {
        return createToken(userId, userName, TYPE_REFRESH, refreshTtlMillis);
    }

    public TokenPayload parseAccessToken(String token) {
        TokenPayload payload = parse(token);
        if (!TYPE_ACCESS.equals(payload.getType())) {
            throw new TokenException(false);
        }

        return payload;
    }

    public TokenPayload parseRefreshToken(String token) {
        TokenPayload payload = parse(token);
        if (!TYPE_REFRESH.equals(payload.getType())) {
            throw new TokenException(false);
        }

        return payload;
    }

    /**
     * payload 明文结构：userId|base64url(userName)|type|expireAt
     */
    private String createToken(Long userId, String userName, String type, long ttlMillis) {
        String encodedUserName = encoder.encodeToString(userName.getBytes(StandardCharsets.UTF_8));
        String expireAt = String.valueOf(System.currentTimeMillis() + ttlMillis);
        String payload = userId + "|" + encodedUserName + "|" + type + "|" + expireAt;
        String payloadPart = encoder.encodeToString(payload.getBytes(StandardCharsets.UTF_8));

        return payloadPart + "." + sign(payloadPart);
    }

    private TokenPayload parse(String token) {
        if (token == null || token.isEmpty()) {
            throw new TokenException(false);
        }

        String[] parts = token.split("\\.");
        if (parts.length != 2) {
            throw new TokenException(false);
        }

        byte[] expected = sign(parts[0]).getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expected, parts[1].getBytes(StandardCharsets.UTF_8))) {
            throw new TokenException(false);
        }

        String payload;
        try {
            payload = new String(decoder.decode(parts[0]), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new TokenException(false);
        }

        String[] fields = payload.split("\\|");
        if (fields.length != 4) {
            throw new TokenException(false);
        }

        long expireAt;
        Long userId;
        try {
            userId = Long.valueOf(fields[0]);
            expireAt = Long.parseLong(fields[3]);
        } catch (NumberFormatException e) {
            throw new TokenException(false);
        }

        if (System.currentTimeMillis() > expireAt) {
            throw new TokenException(true);
        }

        String userName = new String(decoder.decode(fields[1]), StandardCharsets.UTF_8);

        return new TokenPayload(userId, userName, fields[2]);
    }

    private String sign(String content) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));

            return encoder.encodeToString(mac.doFinal(content.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("token sign failed", e);
        }
    }
}
