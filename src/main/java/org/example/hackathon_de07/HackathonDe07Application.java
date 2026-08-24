package org.example.hackathon_de07;

import org.example.hackathon_de07.service.DatabaseInitializeService;
import org.example.hackathon_de07.service.RAGService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class HackathonDe07Application implements CommandLineRunner {
    @Autowired
    private DatabaseInitializeService databaseInitializeService;

    @Autowired
    private RAGService ragService;

    public static void main(String[] args) {
        SpringApplication.run(HackathonDe07Application.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        databaseInitializeService.initializeDatabase();
        ragService.ingestPdfIfEmpty();
    }
}
