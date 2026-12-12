package dev.shipyard.controlplane;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.health.actuate.endpoint.HealthEndpoint;
import org.springframework.boot.health.contributor.Status;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class ControlPlaneApplicationTests {

	@Autowired
	JdbcTemplate jdbc;

	@Autowired
	HealthEndpoint health;

	@Test
	void flywayCreatesCoreTables() {
		List<String> tables = jdbc.queryForList(
				"SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'", String.class);
		assertThat(tables).contains("projects", "deployments");
	}

	@Test
	void healthIsUpWithDatabase() {
		assertThat(health.health().getStatus()).isEqualTo(Status.UP);
	}

	@Test
	void rejectsSlugsThatAreNotDnsLabels() {
		assertThatThrownBy(() -> jdbc.update(
				"INSERT INTO projects (id, slug, name, repo_url) VALUES (?, ?, ?, ?)",
				UUID.randomUUID(), "Bad_Slug", "Bad", "https://github.com/x/y"))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void rejectsUnknownDeploymentStatus() {
		UUID project = UUID.randomUUID();
		jdbc.update("INSERT INTO projects (id, slug, name, repo_url) VALUES (?, ?, ?, ?)",
				project, "status-check", "Status check", "https://github.com/x/y");
		assertThatThrownBy(() -> jdbc.update(
				"INSERT INTO deployments (id, project_id, status) VALUES (?, ?, 'EXPLODED')",
				UUID.randomUUID(), project))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

}
