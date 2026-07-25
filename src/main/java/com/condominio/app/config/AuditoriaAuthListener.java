package com.condominio.app.config;

import com.condominio.app.service.AuditService;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

@Component
public class AuditoriaAuthListener {

    private final AuditService auditService;

    public AuditoriaAuthListener(AuditService auditService) {
        this.auditService = auditService;
    }

    @EventListener
    public void aoLogarComSucesso(AuthenticationSuccessEvent evento) {
        String usuario = evento.getAuthentication().getName();
        auditService.registrar(usuario, "LOGIN_SUCESSO", "Login realizado com sucesso");
    }

    @EventListener
    public void aoFalharLogin(AbstractAuthenticationFailureEvent evento) {
        String usuarioTentado = evento.getAuthentication().getName();
        auditService.registrar(usuarioTentado, "LOGIN_FALHA", evento.getException().getMessage());
    }
}
