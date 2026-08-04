package com.foodstore.config;

import com.foodstore.model.Rol;
import com.foodstore.model.Usuario;
import com.foodstore.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Order(1)
@RequiredArgsConstructor
public class UserLoad implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (usuarioRepository.countActive() == 0) {
            usuarioRepository.save(Usuario.builder()
                    .nombre("Admin")
                    .apellido("FoodStore")
                    .mail("admin@admin.com")
                    .contrasena(passwordEncoder.encode("123456"))
                    .rol(Rol.ADMIN)
                    .build());
        }
    }
}
