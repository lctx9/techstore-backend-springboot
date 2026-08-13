package com.lctx9.techstore.repository.product;

import com.lctx9.techstore.entity.product.ProductDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductDocumentRepository extends ElasticsearchRepository<ProductDocument, String> {
    
    Page<ProductDocument> findByNameContainingOrDescriptionContainingAndActiveTrue(
            String name, String description, Pageable pageable);

    Page<ProductDocument> findByActiveTrue(Pageable pageable);
}
