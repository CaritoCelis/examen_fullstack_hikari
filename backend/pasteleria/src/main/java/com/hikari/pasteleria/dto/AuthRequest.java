package com.hikari.pasteleria.dto;

// DTO para login usando email o username
public record AuthRequest(
        String email,    // desde frontend será email
        String password
) {}
