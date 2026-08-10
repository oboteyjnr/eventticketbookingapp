package com.example.eventticketbookingapp.security;

import com.example.eventticketbookingapp.model.User;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

public class JwtUtil {

	private static final String HMAC_ALGORITHM = "HmacSHA256";
	private final String secretKey;
	private final long expirationSeconds;

	public JwtUtil() {
		this("eventticketbookingapp-secret-key-change-me", 24L * 60L * 60L);
	}

	public JwtUtil(String secretKey, long expirationSeconds) {
		this.secretKey = secretKey;
		this.expirationSeconds = expirationSeconds;
	}

	public String generateToken(User user) {
		long issuedAt = Instant.now().getEpochSecond();
		long expiresAt = issuedAt + expirationSeconds;
		String header = base64UrlEncode("typ=JWT;alg=HS256");
		String payload = base64UrlEncode("sub=" + safeValue(user.getEmail())
				+ ";role=" + safeValue(user.getRole())
				+ ";iat=" + issuedAt
				+ ";exp=" + expiresAt);
		String signature = sign(header + "." + payload);
		return header + "." + payload + "." + signature;
	}

	public String extractUsername(String token) {
		return parsePayload(token).get("sub");
	}

	public String extractRole(String token) {
		return parsePayload(token).get("role");
	}

	public boolean validateToken(String token, String expectedUsername) {
		Map<String, String> claims = parsePayload(token);
		String actualUsername = claims.get("sub");
		String expiration = claims.get("exp");
		if (actualUsername == null || expiration == null) {
			return false;
		}
		if (!actualUsername.equals(expectedUsername)) {
			return false;
		}
		long expiresAt = Long.parseLong(expiration);
		if (Instant.now().getEpochSecond() >= expiresAt) {
			return false;
		}
		return sign(token.substring(0, token.lastIndexOf('.'))).equals(token.substring(token.lastIndexOf('.') + 1));
	}

	private Map<String, String> parsePayload(String token) {
		String[] parts = token.split("\\.");
		if (parts.length != 3) {
			throw new IllegalArgumentException("Invalid token format");
		}
		String payload = base64UrlDecode(parts[1]);
		Map<String, String> claims = new LinkedHashMap<>();
		for (String entry : payload.split(";")) {
			String[] keyValue = entry.split("=", 2);
			if (keyValue.length == 2) {
				claims.put(keyValue[0], keyValue[1]);
			}
		}
		return claims;
	}

	private String sign(String content) {
		try {
			Mac mac = Mac.getInstance(HMAC_ALGORITHM);
			mac.init(new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
			return base64UrlEncode(mac.doFinal(content.getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException | InvalidKeyException exception) {
			throw new IllegalStateException("Unable to sign token", exception);
		}
	}

	private String base64UrlEncode(String value) {
		return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8));
	}

	private String base64UrlEncode(byte[] value) {
		return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
	}

	private String base64UrlDecode(String value) {
		return new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8);
	}

	private String safeValue(String value) {
		return value == null ? "" : value.replace(";", "_").replace("=", "_");
	}
}