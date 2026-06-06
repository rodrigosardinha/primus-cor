<div align="right">

**Português** | [English](README.en.md)

</div>

# PRIMUS

> Plataforma de gestão operacional em tempo real do **Centro de Operações Rio (COR)** — coordenação de atividades, demandas e notificações entre os órgãos da Prefeitura do Rio de Janeiro.

![Java](https://img.shields.io/badge/Java-Java%20EE%206-007396?logo=java&logoColor=white)
![JSF](https://img.shields.io/badge/UI-JSF%202.1%20%2B%20PrimeFaces%205.1-blue)
![Hibernate](https://img.shields.io/badge/ORM-Hibernate%20%2F%20JPA%202.0-59666C?logo=hibernate&logoColor=white)
![MySQL](https://img.shields.io/badge/DB-MySQL-4479A1?logo=mysql&logoColor=white)
![JBoss](https://img.shields.io/badge/Runtime-JBoss%20EAP%206-ED1C24?logo=redhat&logoColor=white)

---

## Sobre o projeto

O **PRIMUS** foi o sistema usado no **Centro de Operações Rio (COR)** para acompanhar a operação da cidade em tempo real. O COR é o órgão que centraliza informações de clima, mobilidade urbana e situações de crise, articulando dezenas de órgãos municipais (CET-Rio, COMLURB, Defesa Civil, Corpo de Bombeiros, CEDAE, Light, entre outros) a partir de uma sala de controle única.

Dentro desse contexto, o PRIMUS organizava o **fluxo de trabalho operacional**: o que precisa ser feito, por quem, onde, com qual prioridade — e quem precisa ser avisado quando algo crítico acontece. O sistema nasceu no esforço de operação dos **Jogos Olímpicos Rio 2016** e **esteve em produção no COR de 2016 até 2023/24**, atravessando a rotina diária do centro por cerca de oito anos.

É um projeto **legado**, escrito inteiramente à mão (sem assistência de IA), e disponibilizado aqui como peça de portfólio que demonstra arquitetura Java EE clássica aplicada a um caso real de grande porte.

## Principais funcionalidades

- 📋 **Gestão de atividades e demandas** — cadastro, acompanhamento de status (aguardando → iniciada → concluída), criticidade, órgão responsável, anexos e geolocalização.
- 🗺️ **Monitoramento operacional** — painel com filtros por criticidade, órgão, região e período, integrado a um dashboard com indicadores em tempo real.
- 🔔 **Notificações automáticas** — regras configuráveis que disparam mensagens para grupos do **Telegram** quando uma atividade/demanda casa com determinados critérios.
- 🔁 **Programação recorrente** — atividades-modelo geradas automaticamente por dia da semana, via agendador **Quartz**.
- 📅 **Escalas operacionais** — organização de turnos e equipes.
- 📊 **Exportação de relatórios** — geração de planilhas Excel (Apache POI) e publicação via FTP.
- 🔌 **API REST** — exposição de atividades, demandas, instalações e workspaces para integração com outros sistemas.

## Arquitetura

O sistema segue uma **arquitetura em camadas** idiomática de Java EE, com responsabilidades bem separadas:

```mermaid
flowchart TD
    UI["JSF + PrimeFaces<br/>(~60 telas .xhtml)"] --> CTRL["Managed Beans<br/>apresentacao.controle"]
    API["API REST<br/>recursos.api"] -. "Basic Auth" .-> SEC["Autenticador + RBAC<br/>recursos.seguranca"]
    API --> CTRL
    CTRL --> SEC
    CTRL --> REPO["Repositórios JPA<br/>recursos.repositorios"]
    REPO --> DOM["Entidades de domínio<br/>(JPA / Hibernate)"]
    DOM --> DB[("MySQL")]
    CTRL --> INT["Integrações<br/>Telegram · SMTP · FTP"]
    SCHED["Agendador Quartz<br/>infra.Programador"] --> REPO
```

| Camada | Pacote | Responsabilidade |
|---|---|---|
| **Apresentação** | `apresentacao.controle` (17 beans) | Managed beans JSF (`@Named`), estado de tela e orquestração |
| **Domínio** | `dominio` | Entidades JPA e regras de negócio; herança via superclasse `Task` |
| **Controle de acesso** | `dominio.controledeacesso` | Modelo de RBAC (grupos de permissão, módulos, tipos de acesso) |
| **Persistência** | `recursos.repositorios` (18 DAOs) | Acesso a dados via JPA/JPQL |
| **API** | `recursos.api` | Endpoints REST (JAX-RS) + filtro de autenticação |
| **Segurança** | `recursos.seguranca` | Autenticação, hashing de senha e autorização |
| **Utilitários** | `recursos.util` | Integração Telegram, upload de arquivos, configuração, e-mail |
| **Infraestrutura** | `infra` | Agendamento (Quartz) e integração de notificações |

## Stack tecnológica

| Categoria | Tecnologia |
|---|---|
| Linguagem / Plataforma | **Java** · **Java EE 6** (JBoss BOM) |
| Runtime alvo | **JBoss AS 7 / EAP 6** |
| Interface | **JSF 2.1** + **PrimeFaces 5.1** (tema AdminLTE/Bootstrap) |
| Injeção de dependência | **CDI** + **EJB 3.1** |
| Persistência | **JPA 2.0** + **Hibernate 3.5.6** → **MySQL** (datasource via JNDI) |
| API REST | **JAX-RS 1.1** (autenticação HTTP Basic) |
| Agendamento | **Quartz 2.2.2** |
| Integrações | **Telegram** (HTTP + SOAP legado via Axis), **SMTP** (JavaMail), **FTP** (Commons Net), **Google Maps** |
| Relatórios | **Apache POI** (Excel), **OpenCSV** |
| Build | **Maven** → empacotamento **WAR** |

## Modelo de domínio (destaques)

- **`Workspace`** — agrupador *multi-tenant*; cada workspace tem suas atividades, demandas, regiões, tipos e permissões (o sistema nasceu com o workspace *Olimpíadas 2016*).
- **`Task`** — superclasse de **`Atividade`** e **`Demanda`**, com status, criticidade, localização e comentários.
- **`Programacao`** — modelo de atividade recorrente por dias da semana.
- **`Notificacao`** + **`GrupoTelegram`** — regras de disparo associadas a grupos do Telegram.
- **`GrupoDePermissoes`** + **`EnumModulo`** (16 módulos) — núcleo do controle de acesso.
- **`Log`** — auditoria das operações.

## API REST

Endpoints sob `/api/*`, protegidos por **HTTP Basic Auth** e por **autorização por módulo** (`RestAuthenticationFilter`):

| Recurso | Caminho | Exemplo |
|---|---|---|
| Atividades | `/api/atividade` | `GET /api/atividade/listar/{data}` |
| Demandas | `/api/demanda` | `GET /api/demanda/listar` · `POST /api/demanda/salvar` |
| Instalações | `/api/instalacao` | `GET /api/instalacao/listar` |
| Workspaces | `/api/workspace` | `GET /api/workspace/listar` |
| Sistema | `/api/sistema/notificar` | disparo de notificação |
| Credenciais | `/api/credenciais/validar` | validação de acesso |

## Segurança e multi-tenancy

- **Autenticação aplicacional** própria (`Autenticador`), com sessão e *hashing* de senha.
- **RBAC granular**: grupos de permissão × 16 módulos × tipos de acesso (visualizar / criar / editar / deletar).
- **Isolamento por `Workspace`**: cada usuário opera dentro do(s) workspace(s) ao(s) qual(is) tem acesso.
- **Configuração externalizada**: tokens, credenciais e endpoints são lidos de variáveis de ambiente / `primus.properties` — nunca ficam no código-fonte (ver abaixo).

## Estrutura do projeto

```
primus/
├── src/main/java/br/gov/rio/cor/primus/
│   ├── apresentacao/      # managed beans JSF + converters
│   ├── dominio/           # entidades JPA + controle de acesso
│   ├── recursos/
│   │   ├── api/           # endpoints REST (JAX-RS)
│   │   ├── repositorios/  # DAOs JPA
│   │   ├── seguranca/     # autenticação e autorização
│   │   └── util/          # Telegram, e-mail, upload, configuração
│   ├── infra/             # agendamento Quartz
│   └── ws/telegram/       # cliente SOAP legado
├── src/main/resources/
│   ├── META-INF/persistence.xml
│   ├── import.sql                    # dados de carga inicial (seed)
│   └── primus.properties.example     # modelo de configuração
└── src/main/webapp/                  # ~60 telas .xhtml + assets
```

## Configuração e execução

> Projeto Java EE 6 voltado ao **JBoss EAP 6 / WildFly** com datasource JNDI (`java:jboss/datasources/primusDS`) para MySQL.

1. **Configurar segredos** — copie o modelo e preencha com valores próprios:
   ```bash
   cp src/main/resources/primus.properties.example src/main/resources/primus.properties
   ```
   Os parâmetros (token do Telegram, FTP, integração do Comando, etc.) também podem ser definidos por **variável de ambiente** (ex.: `TELEGRAM_BOT_TOKEN`) ou propriedade de sistema da JVM (`-Dtelegram.bot.token=...`). A chave do Google Maps é definida no `web.xml` (`primus.googleMapsApiKey`).

2. **Datasource** — configurar `java:jboss/datasources/primusDS` apontando para o MySQL no servidor de aplicação.

3. **Build**:
   ```bash
   mvn clean package
   ```
   Gera o artefato `primus.war` para *deploy* no servidor (context-root `/primus`).

## Autor

**Rodrigo Sardinha** — Engenheiro de Software
Sistema desenvolvido durante atuação no Centro de Operações Rio (COR).
