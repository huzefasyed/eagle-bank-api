package com.eaglebank.dto.auth;

public record LoginResponse(String token, String tokenType, long expiresInSeconds) {
}
