package com.resolveiq.repository;

import com.resolveiq.entity.KnowledgeDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KnowledgeDocumentRepository extends JpaRepository<KnowledgeDocument, Long> {
    List<KnowledgeDocument> findByOrganizationIdOrderByUpdatedAtDesc(Long organizationId);
    Optional<KnowledgeDocument> findByIdAndOrganizationId(Long id, Long organizationId);
}
