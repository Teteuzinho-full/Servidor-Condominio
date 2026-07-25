# Portal do Condomínio

## Visão Geral

**Objetivo do sistema:** oferecer um portal web único para a administração do condomínio — cadastro de moradores, controle de usuários com login próprio, registro de auditoria de tudo que acontece no sistema, e um cadastro interno de clientes (prestadores/fornecedores).

> **Nota sobre este documento:** ele descreve apenas o que está **implementado e funcionando** hoje. Algumas funcionalidades foram planejadas para versões futuras (marcadas como "🔜 Planejado" abaixo) — evite tentar usá-las, pois ainda não existem na tela.

**Fluxo geral de utilização:**
1. O administrador acessa o sistema com o login inicial.
2. O administrador convida moradores por e-mail.
3. Cada morador convidado define seu próprio usuário e senha através de um link recebido por e-mail.
4. A partir daí, cada pessoa loga com sua própria conta.
5. Toda ação relevante (login, convites, cadastros, alterações) fica registrada na tela de Auditoria.

---

## Perfis de acesso

Atualmente o sistema tem **dois perfis implementados**:

| Perfil | O que pode acessar |
|---|---|
| **ADMIN** | Tudo: painel de moradores, Convidar morador, Auditoria, Clientes. |
| **MORADOR** | Painel principal (lista de moradores). Não vê os menus administrativos. |

🔜 **Planejado, ainda não implementado:** perfis **SINDICO** e **PROGRAMMER** com permissões próprias. Hoje, qualquer pessoa que precise de acesso administrativo usa o perfil ADMIN.

---

## Funcionalidades

### ✅ Implementado

- **Login com sessão** — usuário e senha, com bloqueio de rotas por perfil.
- **Gestão de moradores** — lista e cadastro de moradores (nome, unidade, telefone), visível a qualquer pessoa logada.
- **Convites e links** — o admin envia um convite por e-mail para o Gmail do morador; o morador clica no link, define usuário e senha e a conta é ativada.
- **Auditoria** — tela que lista os últimos 200 eventos do sistema (login com sucesso/falha, convites enviados, cadastros concluídos, moradores e clientes adicionados/removidos), com data/hora, usuário e IP de origem.
- **Clientes** — cadastro interno (nome, empresa, e-mail, telefone, observações), separado do cadastro de moradores. Acesso restrito a ADMIN.

### 🔜 Planejado (ainda não implementado)

- Gestão de apartamentos, proprietários e locatários como entidades próprias (hoje só existe "Morador" de forma simples).
- Controle de tags e controle de acesso físico (catracas/portões).
- Histórico de acessos físicos.
- Relatórios.
- Backup automatizado pela própria aplicação (hoje o backup é manual via PostgreSQL — veja a seção Backup).
- Módulo de Infraestrutura (descoberta e monitoramento de dispositivos de rede). Depende de decisão de arquitetura: o scanner de rede só enxerga a rede local de onde ele roda — para monitorar de verdade os equipamentos do condomínio, é preciso rodá-lo numa máquina física dentro da rede do prédio, não na nuvem.
- Portal do morador com funcionalidades próprias além do login.

---

## Infraestrutura

🔜 Este módulo ainda não foi implementado. Quando estiver pronto, esta seção vai explicar:
- O que o módulo faz (descoberta de dispositivos na rede local do condomínio).
- Como iniciar uma descoberta.
- Como interpretar os resultados (dispositivos online/offline, fabricante, etc.).
- Que só usuários ADMIN terão acesso.

---

## Segurança

- **Controle de acesso por perfil**: rotas administrativas (`/admin/**`) exigem perfil ADMIN — reforçado no backend (Spring Security), não só escondendo botões na tela.
- **Senhas protegidas com BCrypt**: nenhuma senha é armazenada em texto puro, nem a do administrador nem a dos moradores.
- **Autenticação por sessão** (cookie), não por JWT — essa foi uma decisão deliberada para manter o sistema simples, já que hoje é um site tradicional (não um app/SPA consumindo API).
- **Auditoria**: login (sucesso e falha), convites, cadastros e alterações de dados ficam registrados com usuário, ação, data/hora e IP.
- **Convites com expiração**: o link de cadastro enviado por e-mail expira em 48 horas e só pode ser usado uma vez.

---

## Instalação

### Pré-requisitos
- Java 17
- Maven
- PostgreSQL

### Passo a passo

```bash
git clone <URL_DO_SEU_REPOSITORIO>
cd servidor-condominio
```

Configure as variáveis de ambiente (veja a lista completa em `README-TECNICO.md`, seção "Docker" e "Ambientes"). No mínimo, para rodar localmente:

```bash
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=condominio
export DB_USER=condominio_user
export DB_PASSWORD=condominio_pass
export GMAIL_USERNAME=seuemail@gmail.com
export GMAIL_APP_PASSWORD=sua_senha_de_app
export APP_URL_BASE=http://localhost:8080
```

Crie o banco e o usuário no PostgreSQL:
```bash
sudo -u postgres psql -c "CREATE USER condominio_user WITH PASSWORD 'condominio_pass';"
sudo -u postgres psql -c "CREATE DATABASE condominio OWNER condominio_user;"
```

Rode:
```bash
mvn spring-boot:run
```

Acesse `http://localhost:8080` e faça login com o usuário administrador padrão (`Alemon` / `XibilauAllado`, ou os valores definidos em `APP_USERNAME`/`APP_PASSWORD`).

Guias completos e específicos para **Oracle Cloud Free Tier** e **GitHub Codespaces** estão em `README-TECNICO.md`, seção "Deploy".

---

## Docker

```bash
docker compose up --build
```

Isso sobe o app e o PostgreSQL juntos. Veja `README-TECNICO.md` para a lista completa de variáveis de ambiente do `docker-compose.yml`.

---

## Banco de Dados (visão simplificada)

O sistema usa **PostgreSQL**, com tabelas criadas automaticamente pelo Hibernate a partir das classes Java (não é preciso escrever SQL manualmente no dia a dia). As tabelas atuais:

- **usuario** — contas de login (admin e moradores), com senha em hash.
- **morador** — dados básicos de moradores (nome, unidade, telefone).
- **cliente** — cadastro interno de clientes/fornecedores.
- **audit_log** — trilha de auditoria.

Detalhes técnicos (colunas, relacionamentos) estão em `README-TECNICO.md`.

---

## Backup

🔜 Não há rotina de backup automatizada pela aplicação ainda. Enquanto isso, o backup é feito diretamente no PostgreSQL:

**Gerar backup:**
```bash
pg_dump -U condominio_user -h localhost condominio > backup_condominio.sql
```

**Restaurar backup:**
```bash
psql -U condominio_user -h localhost condominio < backup_condominio.sql
```

---

## FAQ

**Esqueci a senha do administrador, e agora?**
Não há tela de "esqueci minha senha" ainda. É preciso resetar diretamente no banco (gerando um novo hash BCrypt) ou remover o usuário para que o `DataInitializer` recrie o admin padrão no próximo start (isso só funciona se nenhum usuário com esse `username` existir).

**Posso ter mais de um administrador?**
Sim — hoje isso só pode ser feito manualmente no banco (alterando o campo `papel` de um usuário existente para `ADMIN`). Não existe tela para "promover" um morador a admin.

**O link de convite expirou, o que fazer?**
Peça ao administrador para enviar o convite novamente pela tela "Convidar morador" — reenviar gera um novo link e invalida o anterior.

**O módulo de Infraestrutura já funciona?**
Não. Veja a seção "Infraestrutura" acima.

---

## Changelog

- **Fase 3** — Módulo Clientes (cadastro interno, restrito a ADMIN).
- **Fase 2** — Auditoria (login, convites, cadastros, moradores, clientes).
- **Fase 1** — Login migrado de usuário fixo para contas no banco (tabela `usuario`), papéis ADMIN/MORADOR, fluxo de convite por e-mail.
- **Inicial** — Servidor básico Java + PostgreSQL + login único, deploy em Oracle Cloud Free Tier e GitHub Codespaces.
