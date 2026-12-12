# Shipyard — Project Specification

Self-hosted Platform-as-a-Service (PaaS) · Backend Engineering, Distributed Systems & Infrastructure

## 1. Overview

Shipyard is a self-hosted, developer-focused PaaS that automates building, deploying, hosting and
managing the lifecycle of applications. A developer connects a GitHub repository, configures
deployment settings and triggers a deployment. Shipyard handles source retrieval, builds, Docker
image creation, container execution, networking, health monitoring and deployment management.

Think: a smaller, self-hostable alternative to Railway or Render.

## 2. Core modules

| Module             | Responsibility                                   |
| ------------------ | ------------------------------------------------ |
| Project Management | Create and manage application projects           |
| GitHub Integration | Connect repositories and receive webhook events  |
| Build Engine       | Clone source code and build applications         |
| Container Engine   | Build images and manage Docker containers        |
| Deployment Manager | Deploy, stop, restart and redeploy applications  |
| Networking         | Route traffic and assign public application URLs |
| Logging            | Collect build and runtime logs                   |
| Monitoring         | Health checks and resource utilization           |
| Job Scheduler      | Assign deployment jobs to workers                |
| Worker Management  | Monitor worker availability and execution        |
| Rollback System    | Restore previous successful deployments          |

## 3. Technology stack

Components are introduced progressively, not all at once.

- **Control plane:** Java 25 LTS, Spring Boot, Maven
- **State:** PostgreSQL (projects, deployments, workers, job state); Redis / Redis Streams later
- **Execution:** Docker, Linux
- **Routing:** Nginx or Traefik
- **Dashboard:** React + TypeScript, Tailwind CSS
- **Observability:** Prometheus, Grafana
- **Quality:** JUnit 5, Mockito, Testcontainers, GitHub Actions

## 4. Architecture

```
Developer Dashboard (React · TypeScript)
            │
            ▼
CONTROL PLANE (Spring Boot)         ── decides what should happen
  Project API · Deployment API · Job Scheduler · Worker Registry
  PostgreSQL · Redis (later)
            │  deployment jobs
            ▼
EXECUTION PLANE (Docker workers)    ── actually does the work
  git clone → build → image → container run
            │
            ▼
DEPLOYED APPLICATIONS
  reverse proxy · public URLs · health checks · logs
```

Keeping the control plane separate from the execution plane is one of the most important
architectural decisions in Shipyard.

## 5. Roadmap

| Phase                    | Deliverable                                   |
| ------------------------ | --------------------------------------------- |
| 1. Foundation            | Spring Boot control plane and PostgreSQL      |
| 2. Project management    | Project and repository APIs                   |
| 3. GitHub integration    | Repository connection and webhooks            |
| 4. Build engine          | Source cloning and application builds         |
| 5. Container engine      | Docker image and container management         |
| 6. Networking            | Reverse proxy and public URLs                 |
| 7. Observability         | Logs, health checks and metrics               |
| 8. Distributed workers   | Job scheduling and worker coordination        |
| 9. Reliability           | Retries, recovery and rollbacks               |
| 10. Production hardening | Isolation, authentication and resource limits |

## 6. Scope

**Initial target:** single machine; Spring Boot and Dockerfile-based apps; GitHub integration;
automated builds; container lifecycle; public routing.

**Future target:** multiple workers, distributed scheduling, automatic recovery, rollbacks,
resource management, multiple users.

The first version is a working single-machine PaaS. It doesn't claim to be production-grade cloud
infrastructure. Build a usable end-to-end deployment pipeline first, then grow it towards a
multi-node platform with proper isolation and reliability.

## 7. Portfolio description

Shipyard is a developer-focused, self-hostable Platform-as-a-Service that automates building,
deploying, hosting and managing applications. Built with Java, Spring Boot, PostgreSQL and
Docker, it pulls source from GitHub repositories, builds the application, creates a Docker image
and deploys the container. Its architecture separates the Control Plane (project management,
deployment orchestration, job scheduling) from the Execution Plane (build execution, container
lifecycle, runtime operations).

- GitHub repository integration and automated deployment triggers
- Automated builds and Docker image generation
- Container lifecycle management and deployment orchestration
- Background job execution and worker coordination
- Reverse-proxy routing and public application URLs
- Deployment logs, health monitoring and failure handling
- Persistent deployment state and recovery
- Extensible architecture designed for distributed execution workers
