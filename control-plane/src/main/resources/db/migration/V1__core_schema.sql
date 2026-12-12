-- Core control-plane state: what should exist (projects) and what was attempted (deployments).
-- Workers and jobs arrive in later phases.

CREATE TABLE projects (
    id              UUID PRIMARY KEY,
    slug            VARCHAR(63)  NOT NULL UNIQUE,   -- DNS-label safe; becomes <slug>.<domain>
    name            VARCHAR(255) NOT NULL,
    repo_url        TEXT         NOT NULL,
    default_branch  VARCHAR(255) NOT NULL DEFAULT 'main',
    dockerfile_path VARCHAR(512) NOT NULL DEFAULT 'Dockerfile',
    container_port  INTEGER      NOT NULL DEFAULT 8080 CHECK (container_port BETWEEN 1 AND 65535),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT projects_slug_format CHECK (slug ~ '^[a-z0-9]([a-z0-9-]*[a-z0-9])?$')
);

CREATE TABLE deployments (
    id            UUID PRIMARY KEY,
    project_id    UUID        NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    commit_sha    CHAR(40),
    status        VARCHAR(16) NOT NULL DEFAULT 'QUEUED',
    image_ref     TEXT,
    container_id  VARCHAR(128),
    failure_reason TEXT,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    started_at    TIMESTAMPTZ,
    finished_at   TIMESTAMPTZ,
    CONSTRAINT deployments_status_valid CHECK (status IN
        ('QUEUED', 'BUILDING', 'DEPLOYING', 'RUNNING', 'FAILED', 'STOPPED', 'SUPERSEDED'))
);

CREATE INDEX deployments_project_created_idx ON deployments (project_id, created_at DESC);
-- The scheduler polls for queued work; keep that scan cheap.
CREATE INDEX deployments_queued_idx ON deployments (created_at) WHERE status = 'QUEUED';
