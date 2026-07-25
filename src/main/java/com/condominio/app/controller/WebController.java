package com.condominio.app.controller;

import com.condominio.app.model.Morador;
import com.condominio.app.repository.MoradorRepository;
import com.condominio.app.service.AuditService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class WebController {

    private final MoradorRepository moradorRepository;
    private final AuditService auditService;

    public WebController(MoradorRepository moradorRepository, AuditService auditService) {
        this.moradorRepository = moradorRepository;
        this.auditService = auditService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String raiz() {
        return "redirect:/home";
    }

    @GetMapping("/home")
    public String home(Model model, @AuthenticationPrincipal UserDetails usuario) {
        model.addAttribute("usuario", usuario.getUsername());
        model.addAttribute("moradores", moradorRepository.findAll());
        return "home";
    }

    @PostMapping("/moradores")
    public String adicionarMorador(@RequestParam String nome,
                                    @RequestParam String unidade,
                                    @RequestParam String telefone,
                                    @AuthenticationPrincipal UserDetails usuario) {
        moradorRepository.save(new Morador(nome, unidade, telefone));
        auditService.registrar(usuario.getUsername(), "MORADOR_ADICIONADO", nome + " (" + unidade + ")");
        return "redirect:/home";
    }
}
