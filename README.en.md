<div align="right">

[Português](README.md) | **English**

</div>

# PRIMUS

> Real-time operational management platform of the **Rio Operations Center (COR)** — coordinating tasks, demands and notifications across the City of Rio de Janeiro's agencies.

![Java](https://img.shields.io/badge/Java-Java%20EE%206-007396?logo=java&logoColor=white)
![JSF](https://img.shields.io/badge/UI-JSF%202.1%20%2B%20PrimeFaces%205.1-blue)
![Hibernate](https://img.shields.io/badge/ORM-Hibernate%20%2F%20JPA%202.0-59666C?logo=hibernate&logoColor=white)
![MySQL](https://img.shields.io/badge/DB-MySQL-4479A1?logo=mysql&logoColor=white)
![JBoss](https://img.shields.io/badge/Runtime-JBoss%20EAP%206-ED1C24?logo=redhat&logoColor=white)

---

## About the project

**PRIMUS** was the system used at the **Rio Operations Center (COR)** to track the city's operations in real time. COR is the agency that centralizes weather, urban mobility and crisis information, coordinating dozens of municipal bodies (CET-Rio traffic authority, COMLURB sanitation, Civil Defense, Fire Department, the water and power utilities, among others) from a single control room.

In that context, PRIMUS organized the **operational workflow**: what needs to be done, by whom, where, at what priority — and who must be alerted when something critical happens. The system was born out of the operations effort for the **Rio 2016 Olympic Games** and **ran in production at COR from 2016 until 2023/24**, supporting the center's daily routine for roughly eight years.

This is a **legacy** project, written entirely by hand (no AI assistance), shared here as a portfolio piece that demonstrates classic Java EE architecture applied to a real, large-scale use case.

## Key features

- 📋 **Task and demand management** — registration, status tracking (waiting → started → completed), criticality, responsible agency, attachments and geolocation.
- 🗺️ **Operational monitoring** — a panel with filters by criticality, agency, region and period, paired with a real-time indicators dashboard.
- 🔔 **Automated notifications** — configurable rules that push messages to **Telegram** groups whenever a task/demand matches given criteria.
- 🔁 **Recurring scheduling** — template tasks generated automatically by day of week, via the **Quartz** scheduler.
- 📅 **Operational shifts** — organization of teams and rosters.
- 📊 **Report export** — Excel spreadsheet generation (Apache POI) and publishing over FTP.
- 🔌 **REST API** — exposes tasks, demands, facilities and workspaces for integration with other systems.

## Architecture

The system follows an idiomatic Java EE **layered architecture**, with clearly separated responsibilities:

```mermaid
flowchart TD
    UI["JSF + PrimeFaces<br/>(~60 .xhtml screens)"] --> CTRL["Managed Beans<br/>apresentacao.controle"]
    API["REST API<br/>recursos.api"] -. "Basic Auth" .-> SEC["Authenticator + RBAC<br/>recursos.seguranca"]
    API --> CTRL
    CTRL --> SEC
    CTRL --> REPO["JPA Repositories<br/>recursos.repositorios"]
    REPO --> DOM["Domain entities<br/>(JPA / Hibernate)"]
    DOM --> DB[("MySQL")]
    CTRL --> INT["Integrations<br/>Telegram · SMTP · FTP"]
    SCHED["Quartz scheduler<br/>infra.Programador"] --> REPO
```

| Layer | Package | Responsibility |
|---|---|---|
| **Presentation** | `apresentacao.controle` (17 beans) | JSF managed beans (`@Named`), screen state and orchestration |
| **Domain** | `dominio` | JPA entities and business rules; inheritance via the `Task` superclass |
| **Access control** | `dominio.controledeacesso` | RBAC model (permission groups, modules, access types) |
| **Persistence** | `recursos.repositorios` (18 DAOs) | Data access via JPA/JPQL |
| **API** | `recursos.api` | REST endpoints (JAX-RS) + authentication filter |
| **Security** | `recursos.seguranca` | Authentication, password hashing and authorization |
| **Utilities** | `recursos.util` | Telegram integration, file upload, configuration, e-mail |
| **Infrastructure** | `infra` | Scheduling (Quartz) and notification integration |

## Tech stack

| Category | Technology |
|---|---|
| Language / Platform | **Java** · **Java EE 6** (JBoss BOM) |
| Target runtime | **JBoss AS 7 / EAP 6** |
| UI | **JSF 2.1** + **PrimeFaces 5.1** (AdminLTE/Bootstrap theme) |
| Dependency injection | **CDI** + **EJB 3.1** |
| Persistence | **JPA 2.0** + **Hibernate 3.5.6** → **MySQL** (JNDI datasource) |
| REST API | **JAX-RS 1.1** (HTTP Basic authentication) |
| Scheduling | **Quartz 2.2.2** |
| Integrations | **Telegram** (HTTP + legacy SOAP via Axis), **SMTP** (JavaMail), **FTP** (Commons Net), **Google Maps** |
| Reports | **Apache POI** (Excel), **OpenCSV** |
| Build | **Maven** → **WAR** packaging |

## Domain model (highlights)

- **`Workspace`** — *multi-tenant* grouping; each workspace owns its tasks, demands, regions, types and permissions (the system started with the *Olympics 2016* workspace).
- **`Task`** — superclass of **`Atividade`** (task) and **`Demanda`** (demand), with status, criticality, location and comments.
- **`Programacao`** — recurring-task template by day of week.
- **`Notificacao`** + **`GrupoTelegram`** — trigger rules tied to Telegram groups.
- **`GrupoDePermissoes`** + **`EnumModulo`** (16 modules) — the core of access control.
- **`Log`** — operations audit trail.

## REST API

Endpoints under `/api/*`, protected by **HTTP Basic Auth** and by **per-module authorization** (`RestAuthenticationFilter`):

| Resource | Path | Example |
|---|---|---|
| Tasks | `/api/atividade` | `GET /api/atividade/listar/{date}` |
| Demands | `/api/demanda` | `GET /api/demanda/listar` · `POST /api/demanda/salvar` |
| Facilities | `/api/instalacao` | `GET /api/instalacao/listar` |
| Workspaces | `/api/workspace` | `GET /api/workspace/listar` |
| System | `/api/sistema/notificar` | notification trigger |
| Credentials | `/api/credenciais/validar` | access validation |

## Security and multi-tenancy

- **Application-level authentication** of its own (`Autenticador`), with session handling and password *hashing*.
- **Granular RBAC**: permission groups × 16 modules × access types (view / create / edit / delete).
- **Isolation by `Workspace`**: each user operates within the workspace(s) they have access to.
- **Externalized configuration**: tokens, credentials and endpoints are read from environment variables / `primus.properties` — never stored in source code (see below).

## Project structure

```
primus/
├── src/main/java/br/gov/rio/cor/primus/
│   ├── apresentacao/      # JSF managed beans + converters
│   ├── dominio/           # JPA entities + access control
│   ├── recursos/
│   │   ├── api/           # REST endpoints (JAX-RS)
│   │   ├── repositorios/  # JPA DAOs
│   │   ├── seguranca/     # authentication and authorization
│   │   └── util/          # Telegram, e-mail, upload, configuration
│   ├── infra/             # Quartz scheduling
│   └── ws/telegram/       # legacy SOAP client
├── src/main/resources/
│   ├── META-INF/persistence.xml
│   ├── import.sql                    # initial seed data
│   └── primus.properties.example     # configuration template
└── src/main/webapp/                  # ~60 .xhtml screens + assets
```

## Configuration and running

> A Java EE 6 project targeting **JBoss EAP 6 / WildFly** with a JNDI datasource (`java:jboss/datasources/primusDS`) for MySQL.

1. **Configure secrets** — copy the template and fill in your own values:
   ```bash
   cp src/main/resources/primus.properties.example src/main/resources/primus.properties
   ```
   The parameters (Telegram token, FTP, Comando integration, etc.) can also be supplied via **environment variables** (e.g. `TELEGRAM_BOT_TOKEN`) or JVM system properties (`-Dtelegram.bot.token=...`). The Google Maps key is set in `web.xml` (`primus.googleMapsApiKey`).

2. **Datasource** — configure `java:jboss/datasources/primusDS` pointing to MySQL on the application server.

3. **Build**:
   ```bash
   mvn clean package
   ```
   Produces the `primus.war` artifact for deployment (context-root `/primus`).

## Author

**Rodrigo Sardinha** — Software Engineer
System developed during my time at the Rio Operations Center (COR).
