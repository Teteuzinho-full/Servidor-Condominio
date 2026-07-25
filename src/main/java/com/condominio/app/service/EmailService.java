package com.condominio.app.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remetente;

    @Value("${app.url-base}")
    private String urlBase;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarConvite(String emailDestino, String token) {
        String link = urlBase + "/cadastro?token=" + token;

        SimpleMailMessage mensagem = new SimpleMailMessage();
        mensagem.setFrom(remetente);
        mensagem.setTo(emailDestino);
        mensagem.setSubject("Convite - Portal do Condomínio");
        mensagem.setText(
                "Olá!\n\n" +
                "Você foi convidado a criar sua conta no Portal do Condomínio.\n\n" +
                "Clique no link abaixo para definir seu usuário e senha:\n" +
                link + "\n\n" +
                "Este link expira em 48 horas.\n\n" +
                "Se você não esperava este e-mail, pode ignorá-lo."
        );

        mailSender.send(mensagem);
    }
}
