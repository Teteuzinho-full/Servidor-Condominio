# README Técnico — Portal do Condomínio

Documento voltado a desenvolvedores. Para uma visão de usuário/administrador, veja `README.md`.

> Assim como o README.md, este documento reflete apenas o que está **implementado**. Itens da spec original ainda não construídos (JWT, tags, controle de acesso físico, apartamentos/proprietários/locatários, testes automatizados, Swagger) aparecem na seção "Roadmap", não como se já existissem.

---

## Arquitetura

- **Spring Boot 3.3** (Java 17) — framework principal.
- **Spring MVC + Thymeleaf** — páginas renderizadas no servidor (não é uma API REST consumida por SPA; é um site tradicional).
- **Spring Security 6** — autenticação por sessão (formLogin), autorização por role (`hasRole("ADMIN")`).
- **Spring Data JPA + Hibernate** — ORM; `ddl-auto=update` gera/atualiza tabelas a partir das entidades.
- **PostgreSQL** — banco relacional.
- **Spring Mail** — envio de e-mails de convite via SMTP (Gmail).
- **Docker / Docker Compose** — empacotamento e ambiente local com app + banco juntos.
- **Maven** — build e gerenciamento de dependências (`pom.xml`).

Não há camada JWT nem API REST JSON hoje — decisão consciente (ver conversa de definição de escopo) para manter a autenticação simples enquanto o sistema for um site server-rendered.

---

## Estrutura de Pastas

```
servidor-condominio/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── .devcontainer/                 → configuração do GitHub Codespaces
├── README.md                      → documentação para usuários/admins
├── README-TECNICO.md              → este arquivo
└── src/main/
    ├── java/com/condominio/app/
    │   ├── ServidorCondominioApplication.java   → classe main
    │   ├── config/
    │   │   ├── SecurityConfig.java              → regras de autenticação/autorização
    │   │   ├── DataInitializer.java             → cria o admin padrão no primeiro start
    │   │   └── AuditoriaAuthListener.java       → escuta eventos de login p/ auditoria
    │   ├── controller/
    │   │   ├── WebController.java               → login, home, moradores
    │   │   ├── AdminController.java             → convites, auditoria (ROLE_ADMIN)
    │   │   ├── ClienteController.java           → módulo Clientes (ROLE_ADMIN)
    │   │   └── CadastroController.java          → conclusão pública de cadastro via token
    │   ├── model/
    │   │   ├── Usuario.java                     → conta de login (admin/morador)
    │   │   ├── Morador.java
    │   │   ├── Cliente.java
    │   │   └── AuditLog.java
    │   ├── repository/                          → interfaces Spring Data JPA (uma por entidade)
    │   └── service/
    │       ├── UsuarioService.java              → regra de negócio de convite/cadastro
    │       ├── UsuarioDetailsService.java       → ponte Usuario → Spring Security
    │       ├── EmailService.java                → envio do e-mail de convite
    │       └── AuditService.java                → grava eventos de auditoria
    └── resources/
        ├── application.properties
        ├── static/css/style.css
        └── templates/                           → páginas Thymeleaf (login, home, convite, cadastro, auditoria, clientes...)
```

Não existem ainda pastas `dto/`, `security/` (separada de `config/`) ou `exceptions/` — o projeto ainda é pequeno o suficiente para não precisar dessa granularidade. Recomendo criá-las quando o número de entidades/endpoints crescer (ver Roadmap).

---

## Banco de Dados

Todas as tabelas são geradas automaticamente pelo Hibernate (`spring.jpa.hibernate.ddl-auto=update`) a partir das entidades — não há migrations manuais (Flyway/Liquibase) ainda.

### Tabelas

**usuario**
| Coluna | Tipo | Observação |
|---|---|---|
| id | bigint | PK, auto-incremento |
| email | varchar | único, obrigatório |
| username | varchar | único (nulo até o cadastro ser concluído) |
| senha_hash | varchar | BCrypt |
| papel | varchar | `ADMIN` ou `MORADOR` |
| ativo | boolean | true somente após concluir o cadastro |
| token_convite | varchar | único, nulo após uso |
| token_expiracao | timestamp | validade de 48h do convite |

**morador**
| Coluna | Tipo |
|---|---|
| id | bigint (PK) |
| nome | varchar |
| unidade | varchar |
| telefone | varchar |

**cliente**
| Coluna | Tipo |
|---|---|
| id | bigint (PK) |
| nome | varchar |
| email | varchar |
| telefone | varchar |
| empresa | varchar |
| observacoes | varchar |
| criado_em | timestamp |

**audit_log**
| Coluna | Tipo |
|---|---|
| id | bigint (PK) |
| usuario | varchar |
| acao | varchar |
| detalhes | varchar |
| ip_origem | varchar |
| data_hora | timestamp |

### Relacionamentos

Hoje **não há chaves estrangeiras entre as tabelas** — `Morador`, `Cliente`, `Usuario` e `AuditLog` são independentes entre si (o `usuario` gravado em `audit_log` é uma string solta, não uma FK, de propósito, para preservar o histórico mesmo que a conta seja excluída depois).

### Diagrama ER (simplificado)

```
┌─────────────┐   ┌─────────────┐   ┌─────────────┐   ┌─────────────┐
│   usuario   │   │   morador   │   │   cliente   │   │  audit_log  │
├─────────────┤   ├─────────────┤   ├─────────────┤   ├─────────────┤
│ id (PK)     │   │ id (PK)     │   │ id (PK)     │   │ id (PK)     │
│ email       │   │ nome        │   │ nome        │   │ usuario     │
│ username    │   │ unidade     │   │ email       │   │ acao        │
│ senha_hash  │   │ telefone    │   │ telefone    │   │ detalhes    │
│ papel       │   └─────────────┘   │ empresa     │   │ ip_origem   │
│ ativo       │                     │ observacoes │   │ data_hora   │
│ token_...   │                     │ criado_em   │   └─────────────┘
└─────────────┘                     └─────────────┘

(sem FKs entre as tabelas nesta versão)
```

---

## Endpoints (páginas server-rendered — não é API JSON)

Todas as rotas abaixo retornam HTML (Thymeleaf), não JSON. Não existe API REST hoje (ver Roadmap).

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| GET | `/login` | Público | Tela de login |
| GET | `/` | Autenticado | Redireciona para `/home` |
| GET | `/home` | Autenticado | Painel: lista de moradores |
| POST | `/moradores` | Autenticado | Adiciona morador |
| GET | `/cadastro?token=` | Público | Formulário de conclusão de cadastro (via link do e-mail) |
| POST | `/cadastro` | Público | Conclui o cadastro (define username/senha) |
| GET | `/admin/convites` | ROLE_ADMIN | Formulário para convidar morador |
| POST | `/admin/convites` | ROLE_ADMIN | Envia o convite por e-mail |
| GET | `/admin/auditoria` | ROLE_ADMIN | Lista os últimos 200 eventos de auditoria |
| GET | `/admin/clientes` | ROLE_ADMIN | Lista clientes |
| POST | `/admin/clientes` | ROLE_ADMIN | Adiciona cliente |
| POST | `/admin/clientes/{id}/excluir` | ROLE_ADMIN | Remove cliente |
| POST | `/logout` | Autenticado | Encerra a sessão |
| GET | `/actuator/health` | Público | Healthcheck |

🔜 Endpoints de Infraestrutura (`/api/network/**`, conforme spec original) ainda não existem.

---

## Segurança

- **BCrypt** (`BCryptPasswordEncoder`) para todas as senhas — admin e moradores.
- **Roles**: `Usuario.papel` guarda `"ADMIN"` ou `"MORADOR"`; o Spring Security aplica o prefixo `ROLE_` automaticamente ao usar `.roles(...)` no `UserDetails` e `hasRole(...)` nas regras.
- **Autorização por rota**: `/admin/**` exige `hasRole("ADMIN")`; `/cadastro/**` e `/login` são públicos; tudo o mais exige apenas estar autenticado — definido em `SecurityConfig.filterChain`.
- **Sessão**: padrão do Spring Security (cookie `JSESSIONID`), sem configuração customizada de expiração ainda.
- **Sem JWT** — ver "Arquitetura".
- **Auditoria de autenticação**: `AuditoriaAuthListener` escuta `AuthenticationSuccessEvent` e `AbstractAuthenticationFailureEvent` do próprio Spring Security, sem precisar instrumentar cada controller manualmente.

---

## Fluxos do Sistema

**Login**
`POST /login` (gerado pelo Spring Security a partir do form em `login.html`) → `UsuarioDetailsService.loadUserByUsername` busca no banco (só usuários com `ativo=true`) → sucesso ou falha dispara evento capturado por `AuditoriaAuthListener`.

**Geração de convite**
Admin preenche e-mail em `/admin/convites` → `UsuarioService.convidarMorador` cria (ou reaproveita) um `Usuario` com `ativo=false` e um `tokenConvite` (UUID, validade 48h) → `EmailService.enviarConvite` dispara o e-mail com o link `app.url-base + /cadastro?token=...` → evento `CONVITE_ENVIADO`/`CONVITE_REENVIADO` na auditoria.

**Conclusão de cadastro**
Morador abre o link → `CadastroController` chama `UsuarioService.validarToken` (verifica existência, uso único e expiração) → se válido, mostra formulário → `POST /cadastro` chama `concluirCadastro` (define username, hash da senha, `ativo=true`, invalida o token) → evento `CADASTRO_CONCLUIDO`.

**Auditoria**
Todo evento passa por `AuditService.registrar(usuario, acao, detalhes)`, que também captura o IP de origem da requisição atual (`RequestContextHolder`), respeitando `X-Forwarded-For` quando o app está atrás de proxy (Oracle Cloud com Caddy, ou Codespaces).

**Backup**
🔜 Não é um fluxo do sistema ainda — feito manualmente via `pg_dump`/`psql` (ver README.md).

**Descoberta de dispositivos**
🔜 Não implementado.

---

## Docker

**Dockerfile**: build multi-stage — primeiro estágio (`maven:3.9-eclipse-temurin-17`) compila o `.jar`; segundo estágio (`eclipse-temurin:17-jre-alpine`) só executa, imagem final enxuta.

**docker-compose.yml**: sobe dois serviços, `db` (postgres:16-alpine) e `app` (build local do Dockerfile), com `depends_on` + healthcheck garantindo que o app só sobe depois do banco estar pronto.

**Variáveis de ambiente do serviço `app`:**

| Variável | Padrão no compose | Descrição |
|---|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | `db` / `5432` / `condominio` / `condominio_user` / `condominio_pass` | Conexão com o PostgreSQL |
| `APP_USERNAME`, `APP_PASSWORD` | `Alemon` / `XibilauAllado` | Credenciais do admin criado no primeiro start |
| `APP_ADMIN_EMAIL` | `admin@condominio.local` | E-mail do admin padrão |
| `APP_URL_BASE` | `http://localhost:8080` | Base usada para montar o link de convite |
| `GMAIL_USERNAME`, `GMAIL_APP_PASSWORD` | vazio | Credenciais SMTP (senha de app do Gmail, não a senha normal) |
| `SERVER_PORT` | `8080` | Porta HTTP |

---

## Ambientes

- **Desenvolvimento**: GitHub Codespaces (`.devcontainer/`) ou execução local com `mvn spring-boot:run`. Útil para validar código e telas — **não** reflete a rede física do condomínio (relevante para quando o módulo de Infraestrutura existir).
- **Homologação**: 🔜 não definido ainda — pode reaproveitar a mesma instância Oracle Cloud com um `docker compose` separado em outra porta, ou uma segunda instância Always Free.
- **Produção**: Oracle Cloud Free Tier, com Caddy como proxy reverso fazendo HTTPS (Let's Encrypt) na frente do container `app`. Passo a passo completo na seção "Deploy" abaixo.

---

## Testes

🔜 Não há testes automatizados no projeto ainda (nem unitários nem de integração), apesar de a dependência `spring-boot-starter-test` e `spring-security-test` já estarem no `pom.xml`. Fica como item de Roadmap.

---

## Deploy

### Oracle Cloud Free Tier

1. Criar instância Ubuntu 22.04, shape Always Free (`VM.Standard.A1.Flex`).
2. Abrir portas 80/443/22 na Security List da VCN **e** no `iptables` da instância.
3. Instalar Docker (`apt install docker.io docker-compose-plugin`).
4. `git clone` do repositório na instância, `docker compose up -d --build`.
5. Apontar um registro DNS `A` do domínio para o IP público da instância.
6. Instalar Caddy e configurar um `Caddyfile` com `reverse_proxy localhost:8080` para HTTPS automático via Let's Encrypt.

### GitHub Codespaces

1. Abrir o Codespace a partir do repositório.
2. Instalar Java 17 e PostgreSQL manualmente na primeira vez que o Codespace for criado (ver README.md), já que o `.devcontainer` cobre a estrutura mas cada novo Codespace parte do zero de configuração de banco.
3. Exportar as variáveis de ambiente (banco + e-mail) e rodar `mvn spring-boot:run`.
4. Tornar a porta 8080 pública na aba **Portas** para acessar de outro dispositivo — lembrando que essa URL é temporária, não substitui o domínio de produção.

---

## Troubleshooting

| Sintoma | Causa provável | Solução |
|---|---|---|
| `No plugin found for prefix 'spring-boot'` | Comando rodado fora da pasta `servidor-condominio` | `cd servidor-condominio` antes de rodar Maven |
| `release version 17 not supported` | Java do ambiente é mais antigo que 17 | Instalar JDK 17 e ajustar `JAVA_HOME`/`PATH` |
| App não sobe, erro de conexão recusada com PostgreSQL | Banco não está rodando ou variáveis `DB_*` erradas | Confirmar `sudo service postgresql start` e as variáveis de ambiente |
| `sudo` fica pedindo senha em loop no Codespaces | Estado do terminal "travado" | Fechar o terminal e abrir um novo |
| Não consigo acessar a porta do Codespaces de outro dispositivo | Porta com visibilidade "Private" | Marcar a porta como "Public" na aba Portas |
| E-mail de convite não chega | Senha normal do Gmail em vez de senha de app, ou 2FA desativado na conta | Gerar uma senha de app em https://myaccount.google.com/apppasswords |

---

## Roadmap

- Perfis SINDICO e PROGRAMMER, com regras de autorização próprias.
- Entidades de Apartamento, Proprietário e Locatário (hoje simplificadas em `Morador`).
- Controle de tags e controle de acesso físico + histórico de acessos.
- Relatórios.
- Backup automatizado pela aplicação (agendado + restauração pela interface).
- Módulo Infraestrutura: tabelas `network_devices` e `network_scan_log`, endpoints `/api/network/**`, descoberta real de dispositivos — depende de decidir onde o scanner roda fisicamente (ver README.md).
- Testes automatizados (unitários e de integração).
- Documentação Swagger/OpenAPI.
- Eventual introdução de JWT, caso surja necessidade de consumir os dados por app mobile ou outro sistema externo.
