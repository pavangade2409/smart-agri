package com.agri.crop.security;

public record CropPrincipal(Long userId, String email, String role) {
}
