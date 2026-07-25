package com.condominio.app.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // username de quem realizou a acao, ou "anonimo" se nao autenticado (ex: tentativa de login)
    private String usuario;

    // ex: LOGIN_SUCESSO, LOGIN_FALHA, CONVITE_ENVIADO, CADASTRO_CONCLUIDO, MORADOR_ADICIONADO, CLIENTE_ADICIONADO
    private String acao;

    private String detalhes;

    private String ipOrigem;

    private LocalDateTime dataHora = LocalDateTime.now();

    public AuditLog() {
    }

    public AuditLog(String usuario, String acao, String detalhes, String ipOrigem) {
        this.usuario = usuario;
        this.acao = acao;
        this.detalhes = detalhes;
        this.ipOrigem = ipOrigem;
    }

    public Long getId() {
        return id;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getAcao() {
        return acao;
    }

    public String getDetalhes() {
        return detalhes;
    }

    public String getIpOrigem() {
        return ipOrigem;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }
}
