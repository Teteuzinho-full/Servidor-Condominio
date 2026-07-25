package com.condominio.app.controller;

import com.condominio.app.model.Usuario;
import com.condominio.app.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Rota publica (ver SecurityConfig: /cadastro/** e permitAll).
 * Usada quando o morador clica no link recebido por e-mail.
 */
@Controller
public class CadastroController {

    private final UsuarioService usuarioService;

    public CadastroController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/cadastro")
    public String tela(@RequestParam String token, Model model) {
        try {
            Usuario usuario = usuarioService.validarToken(token);
            model.addAttribute("email", usuario.getEmail());
            model.addAttribute("token", token);
            return "cadastro";
        } catch (Exception e) {
            model.addAttribute("erro", e.getMessage());
            return "cadastro-erro";
        }
    }

    @PostMapping("/cadastro")
    public String concluir(@RequestParam String token,
                            @RequestParam String username,
                            @RequestParam String senha,
                            Model model) {
        try {
            usuarioService.concluirCadastro(token, username, senha);
            return "redirect:/login?cadastroConcluido";
        } catch (Exception e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("token", token);
            return "cadastro-erro";
        }
    }
}
