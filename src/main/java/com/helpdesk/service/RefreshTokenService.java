package com.helpdesk.service;

import com.helpdesk.entity.RefreshToken;
import com.helpdesk.entity.Usuario;
import com.helpdesk.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${app.jwt.refresh-expiration}")
    private long refreshExpiration;

    @Transactional
    public RefreshToken create(Usuario usuario) {
        RefreshToken token = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .usuario(usuario)
                .expiraEn(LocalDateTime.now().plusSeconds(refreshExpiration / 1000))
                .revocado(false)
                .build();
        return refreshTokenRepository.save(token);
    }

    @Transactional(readOnly = true)
    public RefreshToken findByToken(String token) {
        return refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Refresh token no encontrado"));
    }

    @Transactional
    public void revoke(RefreshToken token) {
        token.setRevocado(true);
        refreshTokenRepository.save(token);
    }

    @Transactional
    public void revokeAllByUsuario(Long usuarioId) {
        refreshTokenRepository.revokeAllByUsuarioId(usuarioId);
    }

    @Transactional
    @Scheduled(fixedRate = 3600000)
    public void cleanupExpiredOrRevoked() {
        refreshTokenRepository.deleteExpiredOrRevoked(LocalDateTime.now());
        log.debug("Limpieza de refresh tokens expirados/revocados ejecutada");
    }
}
