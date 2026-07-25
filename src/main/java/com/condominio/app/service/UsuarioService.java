package com.condominio.app.service;

import com.condominio.app.model.Usuario;
import com.condominio.app.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public UsuarioService(UsuarioRepository usuarioRepository,
                           EmailService emailService,
                           PasswordEncoder passwordEncoder,
                           AuditService auditService) {
        this.usuarioRepository = usuarioRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    /**
     * Cria (ou reaproveita, se ainda pendente) um convite para o e-mail informado
     * e dispara o e-mail com o link de cadastro.
     */
    @Transactional
    public void convidarMorador(String email, String adminResponsavel) {
        if (usuarioRepository.existsByEmail(email)) {
            Usuario existente = usuarioRepository.findByEmail(email).orElseThrow();
            if (existente.isAtivo()) {
                throw new IllegalStateException("Este e-mail já possui uma conta ativa.");
            }
            // já tem convite pendente: gera um novo token e reenvia
            existente.setTokenConvite(UUID.randomUUID().toString());
            existente.setTokenExpiracao(LocalDateTime.now().plusHours(48));
            usuarioRepository.save(existente);
            emailService.enviarConvite(email, existente.getTokenConvite());
            auditService.registrar(adminResponsavel, "CONVITE_REENVIADO", "Convite reenviado para " + email);
            return;
        }

        Usuario novo = new Usuario();
        novo.setEmail(email);
        novo.setPapel("MORADOR");
        novo.setAtivo(false);
        novo.setTokenConvite(UUID.randomUUID().toString());
        novo.setTokenExpiracao(LocalDateTime.now().plusHours(48));
        usuarioRepository.save(novo);

        emailService.enviarConvite(email, novo.getTokenConvite());
        auditService.registrar(adminResponsavel, "CONVITE_ENVIADO", "Convite enviado para " + email);
    }

    /**
     * Valida o token do link de cadastro e retorna o usuário pendente, se o token
     * existir e ainda não tiver expirado.
     */
    public Usuario validarToken(String token) {
        Usuario usuario = usuarioRepository.findByTokenConvite(token)
                .orElseThrow(() -> new IllegalArgumentException("Convite inválido."));

        if (usuario.isAtivo()) {
            throw new IllegalStateException("Este convite já foi utilizado.");
        }
        if (usuario.getTokenExpiracao().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Este convite expirou. Peça um novo convite ao administrador.");
        }
        return usuario;
    }

    /**
     * Conclui o cadastro: define usuário e senha, ativa a conta e invalida o token.
     */
    @Transactional
    public void concluirCadastro(String token, String username, String senha) {
        Usuario usuario = validarToken(token);

        if (usuarioRepository.existsByUsername(username)) {
            throw new IllegalStateException("Este nome de usuário já está em uso.");
        }

        usuario.setUsername(username);
        usuario.setSenhaHash(passwordEncoder.encode(senha));
        usuario.setAtivo(true);
        usuario.setTokenConvite(null);
        usuario.setTokenExpiracao(null);

        usuarioRepository.save(usuario);
        auditService.registrar(username, "CADASTRO_CONCLUIDO", "Conta criada a partir de convite para " + usuario.getEmail());
    }
}
