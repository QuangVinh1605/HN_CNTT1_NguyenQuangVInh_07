package org.example.hackathon_de07.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RAGService {

    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;

    public RAGService(VectorStore vectorStore, JdbcTemplate jdbcTemplate) {
        this.vectorStore = vectorStore;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void ingestPdfIfEmpty() {
        try {
            Integer count = jdbcTemplate.queryForObject("SELECT count(*) FROM vector_store", Integer.class);
            if (count != null && count > 0) {
                System.out.println("Vector store already contains data (" + count + " rows). Skip ingestion.");
                return;
            }
        } catch (Exception e) {
            System.out.println("Table vector_store count check failed or table empty, starting PDF ingestion...");
        }

        System.out.println("Vector store is empty, starting to ingest PDF...");

        try {
            ClassPathResource pdfResource = new ClassPathResource("De07_FoodHub_ThongTin.pdf");
            TikaDocumentReader reader = new TikaDocumentReader(pdfResource);
            List<Document> documents = reader.get();

            List<Document> chunkedDocuments = chunkDocuments(documents);

            for (Document doc : chunkedDocuments) {
                doc.getMetadata().put("source", "De07_FoodHub_ThongTin.pdf");
            }

            vectorStore.add(chunkedDocuments);
            System.out.println("PDF ingested successfully. Total chunks: " + chunkedDocuments.size());
        } catch (Exception e) {
            System.err.println("Error ingesting PDF: " + e.getMessage());
            throw new RuntimeException("Failed to ingest PDF", e);
        }
    }

    private List<Document> chunkDocuments(List<Document> documents) {
        return documents.stream()
                .flatMap(doc -> {
                    String content = doc.getText();
                    if (content == null || content.trim().isEmpty()) {
                        return java.util.stream.Stream.empty();
                    }

                    String[] paragraphs = content.split("\\n\\s*\\n");
                    return java.util.Arrays.stream(paragraphs)
                            .filter(p -> !p.trim().isEmpty())
                            .map(p -> {
                                Document chunk = new Document(p.trim(), doc.getMetadata());
                                return chunk;
                            });
                })
                .toList();
    }

    public String searchRestaurantInfo(String question) {
        var results = vectorStore.similaritySearch(
                org.springframework.ai.vectorstore.SearchRequest.builder()
                        .query(question)
                        .topK(5)
                        .build()
        );
        if (results.isEmpty()) {
            return "Không tìm thấy thông tin liên quan trong tài liệu nhà hàng.";
        }

        StringBuilder context = new StringBuilder();
        for (int i = 0; i < results.size(); i++) {
            context.append("Đoạn ").append(i + 1).append(":\n")
                    .append(results.get(i).getText())
                    .append("\n\n");
        }
        return context.toString();
    }
}