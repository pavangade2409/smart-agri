package com.agri.farm.security;

public record FarmerPrincipal(Long userId, String email, String role) {
}
