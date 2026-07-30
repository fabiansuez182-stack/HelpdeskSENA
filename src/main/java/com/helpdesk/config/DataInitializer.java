package com.helpdesk.config;

import com.helpdesk.entity.Usuario;
import com.helpdesk.enums.Rol;
import com.helpdesk.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!usuarioRepository.existsByEmail("admin@helpdesk.com")) {
            Usuario admin = Usuario.builder()
                    .nombre("Administrador")
                    .email("admin@helpdesk.com")
                    .password(passwordEncoder.encode("admin123"))
                    .rol(Rol.ADMIN)
                    .build();
            usuarioRepository.save(admin);
            log.info("Usuario ADMIN por defecto creado: admin@helpdesk.com / admin123");
        }

        if (!usuarioRepository.existsByEmail("soporte@helpdesk.com")) {
            Usuario soporte = Usuario.builder()
                    .nombre("Soporte")
                    .email("soporte@helpdesk.com")
                    .password(passwordEncoder.encode("soporte123"))
                    .rol(Rol.SOPORTE)
                    .build();
            usuarioRepository.save(soporte);
            log.info("Usuario SOPORTE por defecto creado: soporte@helpdesk.com / soporte123");
        }
    }
}
