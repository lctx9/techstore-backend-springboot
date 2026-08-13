package com.lctx9.techstore.service.chatbot;

import com.lctx9.techstore.entity.product.Product;
import com.lctx9.techstore.repository.product.ProductRepository;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProductVectorStoreInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;

    @Value("${app.ai.provider:mock}")
    private String provider;

    public ProductVectorStoreInitializer(
            ProductRepository productRepository,
            EmbeddingStore<TextSegment> embeddingStore,
            EmbeddingModel embeddingModel) {
        this.productRepository = productRepository;
        this.embeddingStore = embeddingStore;
        this.embeddingModel = embeddingModel;
    }

    @Override
    public void run(String... args) {
        if ("mock".equalsIgnoreCase(provider)) {
            System.out.println("AI Chatbot running in MOCK mode. Skipping Vector Store initialization.");
            return;
        }

        System.out.println("Initializing Vector Store with active products...");
        List<Product> products = productRepository.findAll().stream()
                .filter(p -> p.getDeletedAt() == null && p.isActive())
                .toList();

        for (Product product : products) {
            String content = String.format(
                    "Product ID: %d. Name: %s. Brand: %s. Category: %s. Description: %s. Base Price: %s USD.",
                    product.getId(),
                    product.getName(),
                    product.getBrand().getName(),
                    product.getCategory().getName(),
                    product.getDescription(),
                    product.getBasePrice().toString()
            );

            TextSegment segment = TextSegment.from(content);
            try {
                embeddingStore.add(embeddingModel.embed(segment).content(), segment);
            } catch (Exception e) {
                System.err.println("Failed to embed product: " + product.getName() + " -> " + e.getMessage());
            }
        }
        System.out.println("Vector Store initialized successfully with " + products.size() + " products.");
    }
}
