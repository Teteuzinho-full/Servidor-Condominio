package com.condominio.app.controller;

import com.condominio.app.repository.AuditLogRepository;
import com.condominio.app.service.UsuarioService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Rotas em /admin/** - protegidas por ROLE_ADMIN no SecurityConfig.
 */
@Controller
public class AdminController {

    private final UsuarioService usuarioService;
    private final AuditLogRepository auditLogRepository;

    public AdminController(UsuarioService usuarioService, AuditLogRepository auditLogRepository) {
        this.usuarioService = usuarioService;
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping("/admin/convites")
    public String formularioConvite() {
        return "convite";
    }

    @PostMapping("/admin/convites")
    public String enviarConvite(@RequestParam String email,
                                 @AuthenticationPrincipal UserDetails admin,
                                 Model model) {
        try {
            usuarioService.convidarMorador(email, admin.getUsername());
            model.addAttribute("sucesso", "Convite enviado para " + email);
        } catch (Exception e) {
            model.addAttribute("erro", e.getMessage());
        }
        return "convite";
    }

    @GetMapping("/admin/auditoria")
    public String auditoria(Model model) {
        model.addAttribute("registros", auditLogRepository.findTop200ByOrderByDataHoraDesc());
        return "auditoria";
    }
}
