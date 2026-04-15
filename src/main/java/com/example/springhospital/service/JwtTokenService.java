package com.example.springhospital.service;

import com.example.springhospital.model.RoleType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

@Service
public class JwtTokenService {

    private final String secret;
    private final long expirationSeconds;

    public JwtTokenService(@Value("${app.jwt.secret:spring-hospital-secret-key}") String secret,
                           @Value("${app.jwt.expiration-seconds:86400}") long expirationSeconds) {
        this.secret = secret;
        this.expirationSeconds = expirationSeconds;
    }

    public String createToken(Long userId, String username, RoleType role) {
        long issuedAt = Instant.now().getEpochSecond();
        long expiresAt = issuedAt + expirationSeconds;
        String header = base64Url("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        String payloadJson = String.format("{\"sub\":\"%s\",\"uid\":%d,\"name\":\"%s\",\"role\":\"%s\",\"iat\":%d,\"exp\":%d}",
                userId, userId, escape(username), role.name(), issuedAt, expiresAt);
        String payload = base64Url(payloadJson);
        String signature = sign(header + "." + payload);
        return header + "." + payload + "." + signature;
    }

    public JwtClaims parseToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("token不能为空");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("token格式错误");
        }
        String content = parts[0] + "." + parts[1];
        String expectedSignature = sign(content);
        if (!expectedSignature.equals(parts[2])) {
            throw new IllegalArgumentException("token签名无效");
        }
        String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        long exp = extractLong(payloadJson, "exp");
        long uid = extractLong(payloadJson, "uid");
        String name = extractString(payloadJson, "name");
        String role = extractString(payloadJson, "role");
        if (Instant.now().getEpochSecond() > exp) {
            throw new IllegalArgumentException("token已过期");
        }
        return new JwtClaims(uid, name, parseRole(role));
    }

    private String sign(String content) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (Exception e) {
            throw new IllegalStateException("生成JWT失败", e);
        }
    }

    private String base64Url(String content) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(content.getBytes(StandardCharsets.UTF_8));
    }

    private String escape(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private long extractLong(String json, String key) {
        String marker = "\"" + key + "\":";
        int index = json.indexOf(marker);
        if (index < 0) {
            throw new IllegalArgumentException("token缺少字段: " + key);
        }
        int start = index + marker.length();
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) {
            end++;
        }
        return Long.parseLong(json.substring(start, end));
    }

    private String extractString(String json, String key) {
        String marker = "\"" + key + "\":\"";
        int index = json.indexOf(marker);
        if (index < 0) {
            throw new IllegalArgumentException("token缺少字段: " + key);
        }
        int start = index + marker.length();
        int end = json.indexOf("\"", start);
        if (end < 0) {
            throw new IllegalArgumentException("token字段格式错误: " + key);
        }
        return json.substring(start, end).replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private RoleType parseRole(String role) {
        if (role == null || role.isBlank()) {
            return RoleType.PATIENT;
        }
        try {
            return RoleType.valueOf(role.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return RoleType.PATIENT;
        }
    }

    public record JwtClaims(Long userId, String username, RoleType role) {}
}
