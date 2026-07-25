package com.condominio.app.service;

import com.condominio.app.model.AuditLog;
import com.condominio.app.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void registrar(String usuario, String acao, String detalhes) {
        auditLogRepository.save(new AuditLog(usuario, acao, detalhes, ipDaRequisicaoAtual()));
    }

    /**
     * Tenta obter o IP de origem da requisicao HTTP em andamento (funciona quando
     * chamado de dentro de um controller, durante uma requisicao web normal).
     * Retorna "desconhecido" fora desse contexto (ex: jobs em background).
     */
    private String ipDaRequisicaoAtual() {
        try {
            ServletRequestAttributes attrs =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) {
                return "desconhecido";
            }
            HttpServletRequest request = attrs.getRequest();

            // Respeita cabecalho de proxy reverso (Oracle Cloud atras de Caddy/NGINX, Codespaces)
            String forwardedFor = request.getHeader("X-Forwarded-For");
            if (forwardedFor != null && !forwardedFor.isBlank()) {
                return forwardedFor.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        } catch (Exception e) {
            return "desconhecido";
        }
    }
}
