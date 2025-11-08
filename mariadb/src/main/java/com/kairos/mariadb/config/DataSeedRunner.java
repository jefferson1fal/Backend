package com.kairos.mariadb.config;

import com.kairos.mariadb.domain.Usuario;
import com.kairos.mariadb.domain.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeedRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeedRunner.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        String email = "user@nextmail.com";
        usuarioRepository.findByEmail(email).ifPresentOrElse(u -> {
            log.info("Usuario seed ya existe: {}", email);
        }, () -> {
            Usuario nuevo = Usuario.builder()
                    .email(email)
                    .nombre("Usuario Demo")
                    .passwordHash(passwordEncoder.encode("123456"))
                    .build();
            usuarioRepository.save(nuevo);
            log.info("Usuario seed creado: {} / 123456", email);
        });
    }
}
