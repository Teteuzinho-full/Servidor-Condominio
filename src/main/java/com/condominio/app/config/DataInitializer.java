package com.condominio.app.config;

import com.condominio.app.model.Usuario;
import com.condominio.app.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Ao subir a aplicacao, garante que exista pelo menos um usuario ADMIN no banco.
 * Isso preserva o comportamento atual (login Alemon/XibilauAllado por padrao,
 * sobrescritivel por variaveis de ambiente) mesmo agora que a autenticacao
 * passou a vir do banco de dados em vez de estar fixa em memoria.
 *
 * So cria o admin se ainda nao existir nenhum usuario com esse username -
 * nao sobrescreve senha de um admin ja existente em execucoes seguintes.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.security.username:Alemon}")
    private String adminUsername;

    @Value("${app.security.password:XibilauAllado}")
    private String adminPassword;

    @Value("${app.security.email:admin@condominio.local}")
    private String adminEmail;

    public DataInitializer(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.existsByUsername(adminUsername)) {
            return;
        }

        Usuario admin = new Usuario();
        admin.setUsername(adminUsername);
        admin.setEmail(adminEmail);
        admin.setSenhaHash(passwordEncoder.encode(adminPassword));
        admin.setPapel("ADMIN");
        admin.setAtivo(true);

        usuarioRepository.save(admin);
    }
}
