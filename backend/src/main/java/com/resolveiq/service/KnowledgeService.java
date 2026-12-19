package com.resolveiq.service;

import com.resolveiq.dto.KnowledgeRequest;
import com.resolveiq.dto.KnowledgeResponse;
import com.resolveiq.entity.KnowledgeDocument;
import com.resolveiq.entity.User;
import com.resolveiq.exception.ApiException;
import com.resolveiq.repository.KnowledgeDocumentRepository;
import com.resolveiq.repository.UserRepository;
import com.resolveiq.security.AuthUser;
import com.resolveiq.security.SecurityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class KnowledgeService {

    private final KnowledgeDocumentRepository knowledgeDocumentRepository;
    private final UserRepository userRepository;
    private final AiIndexService aiIndexService;

    public KnowledgeService(
            KnowledgeDocumentRepository knowledgeDocumentRepository,
            UserRepository userRepository,
            AiIndexService aiIndexService
    ) {
        this.knowledgeDocumentRepository = knowledgeDocumentRepository;
        this.userRepository = userRepository;
        this.aiIndexService = aiIndexService;
    }

    public List<KnowledgeResponse> list() {
        AuthUser current = SecurityUtils.currentUser();
        return knowledgeDocumentRepository.findByOrganizationIdOrderByUpdatedAtDesc(current.getOrganizationId())
                .stream()
                .map(KnowledgeResponse::from)
                .toList();
    }

    @Transactional
    public KnowledgeResponse create(KnowledgeRequest request) {
        AuthUser current = requireStaff();
        User actor = userRepository.findById(current.getId()).orElseThrow();
        KnowledgeDocument document = new KnowledgeDocument();
        document.setOrganization(actor.getOrganization());
        document.setTitle(request.title().trim());
        document.setContent(request.content().trim());
        document.setCategory(request.category());
        document.setCreatedBy(actor);
        knowledgeDocumentRepository.save(document);
        aiIndexService.reindexOrganization(current.getOrganizationId());
        return KnowledgeResponse.from(document);
    }

    @Transactional
    public KnowledgeResponse update(Long id, KnowledgeRequest request) {
        AuthUser current = requireStaff();
        KnowledgeDocument document = knowledgeDocumentRepository.findByIdAndOrganizationId(id, current.getOrganizationId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Knowledge article not found"));
        document.setTitle(request.title().trim());
        document.setContent(request.content().trim());
        document.setCategory(request.category());
        knowledgeDocumentRepository.save(document);
        aiIndexService.reindexOrganization(current.getOrganizationId());
        return KnowledgeResponse.from(document);
    }

    @Transactional
    public void delete(Long id) {
        AuthUser current = requireStaff();
        KnowledgeDocument document = knowledgeDocumentRepository.findByIdAndOrganizationId(id, current.getOrganizationId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Knowledge article not found"));
        knowledgeDocumentRepository.delete(document);
        aiIndexService.reindexOrganization(current.getOrganizationId());
    }

    private AuthUser requireStaff() {
        AuthUser current = SecurityUtils.currentUser();
        if (!current.isStaff()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Staff access required");
        }
        return current;
    }
}
