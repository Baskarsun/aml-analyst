package com.framl.api.health;

import org.springframework.stereotype.Service;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import org.springframework.data.neo4j.core.Neo4jClient;
import java.util.Map;
import java.util.HashMap;
import com.framl.api.dto.HealthStatus;

@Service
public class HealthService {

    private final DataSource dataSource;
    private final Neo4jClient neo4jClient;

    public HealthService(DataSource dataSource, Neo4jClient neo4jClient) {
        this.dataSource = dataSource;
        this.neo4jClient = neo4jClient;
    }

    public HealthStatus checkHealth() {
        String postgresStatus = checkPostgres();
        String neo4jStatus = checkNeo4j();
        
        String globalStatus = "UP";
        if ("DOWN".equals(postgresStatus) || "DOWN".equals(neo4jStatus)) {
            globalStatus = "DOWN";
        }

        Map<String, String> services = new HashMap<>();
        services.put("postgres", postgresStatus);
        services.put("neo4j", neo4jStatus);

        return new HealthStatus(globalStatus, services);
    }

    private String checkPostgres() {
        try (Connection conn = dataSource.getConnection()) {
            return conn.isValid(1) ? "UP" : "DOWN";
        } catch (SQLException e) {
            return "DOWN";
        }
    }

    private String checkNeo4j() {
        try {
            // Run a lightweight Cypher query
            neo4jClient.query("RETURN 1").fetch().one();
            return "UP";
        } catch (Exception e) {
            return "DOWN";
        }
    }
}
