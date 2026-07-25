package com.condominio.app.controller;

import com.condominio.app.model.Cliente;
import com.condominio.app.repository.ClienteRepository;
import com.condominio.app.service.AuditService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Modulo Clientes - rotas em /admin/clientes, protegidas por ROLE_ADMIN
 * (regra ja existente em SecurityConfig para tudo em /admin/**).
 */
@Controller
public class ClienteController {

    private final ClienteRepository clienteRepository;
    private final AuditService auditService;

    public ClienteController(ClienteRepository clienteRepository, AuditService auditService) {
        this.clienteRepository = clienteRepository;
        this.auditService = auditService;
    }

    @GetMapping("/admin/clientes")
    public String listar(Model model) {
        model.addAttribute("clientes", clienteRepository.findAll());
        return "clientes";
    }

    @PostMapping("/admin/clientes")
    public String adicionar(@RequestParam String nome,
                             @RequestParam(required = false) String email,
                             @RequestParam(required = false) String telefone,
                             @RequestParam(required = false) String empresa,
                             @RequestParam(required = false) String observacoes,
                             @AuthenticationPrincipal UserDetails usuario) {
        clienteRepository.save(new Cliente(nome, email, telefone, empresa, observacoes));
        auditService.registrar(usuario.getUsername(), "CLIENTE_ADICIONADO", nome);
        return "redirect:/admin/clientes";
    }

    @PostMapping("/admin/clientes/{id}/excluir")
    public String excluir(@org.springframework.web.bind.annotation.PathVariable Long id,
                           @AuthenticationPrincipal UserDetails usuario) {
        clienteRepository.findById(id).ifPresent(cliente -> {
            clienteRepository.deleteById(id);
            auditService.registrar(usuario.getUsername(), "CLIENTE_REMOVIDO", cliente.getNome());
        });
        return "redirect:/admin/clientes";
    }
}
