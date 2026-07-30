package com.helpdesk.service;

import com.helpdesk.dto.AuthResponse;
import com.helpdesk.dto.LoginRequest;
import com.helpdesk.dto.RegistroRequest;
import com.helpdesk.entity.RefreshToken;
import com.helpdesk.entity.Usuario;
import com.helpdesk.enums.Rol;
import com.helpdesk.exception.EmailAlreadyExistsException;
import com.helpdesk.repository.UsuarioRepository;
import com.helpdesk.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse registrar(RegistroRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(
                    "El email " + request.getEmail() + " ya está registrado");
        }

        Usuario usuario = Usuario.builder()
                .nombre(request.getNombre())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .rol(Rol.USUARIO)
                .build();

        usuario = usuarioRepository.save(usuario);
        log.info("Usuario registrado: {}", usuario.getEmail());

        return buildAuthResponse(usuario);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Credenciales inválidas");
        }

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));

        log.info("Login exitoso: {}", usuario.getEmail());
        return buildAuthResponse(usuario);
    }

    @Transactional
    public AuthResponse refresh(String refreshTokenStr) {
        RefreshToken refreshToken = refreshTokenService.findByToken(refreshTokenStr);

        if (refreshToken.isRevocado()) {
            throw new IllegalArgumentException("Refresh token revocado");
        }
        if (refreshToken.getExpiraEn().isBefore(java.time.LocalDateTime.now())) {
            throw new IllegalArgumentException("Refresh token expirado");
        }

        refreshTokenService.revoke(refreshToken);

        Usuario usuario = refreshToken.getUsuario();
        log.info("Refresh token renovado para: {}", usuario.getEmail());
        return buildAuthResponse(usuario);
    }

    @Transactional
    public void logout(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        refreshTokenService.revokeAllByUsuario(usuario.getId());
        log.info("Logout ejecutado para: {}", email);
    }

    private AuthResponse buildAuthResponse(Usuario usuario) {
        String accessToken = jwtProvider.generateAccessToken(
                usuario.getId(), usuario.getEmail(), usuario.getRol());
        RefreshToken refreshToken = refreshTokenService.create(usuario);

        return AuthResponse.builder()
                .id(usuario.getId())
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .email(usuario.getEmail())
                .rol(usuario.getRol())
                .build();
    }
}
