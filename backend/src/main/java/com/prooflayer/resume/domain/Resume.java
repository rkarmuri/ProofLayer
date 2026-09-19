package com.prooflayer.resume.domain;

import com.prooflayer.candidate.domain.Candidate;
import com.prooflayer.shared.domain.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "resumes")
public class Resume extends AuditedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_id", nullable = false)
    private Candidate candidate;

    @Column(name = "original_filename", nullable = false)
    private String originalFilename;

    @Column(name = "content_type", nullable = false)
    private String contentType;

    @Column(name = "storage_reference", nullable = false)
    private String storageReference;

    @Column(name = "extracted_text")
    private String extractedText;

    protected Resume() {
    }

    public Resume(
            Candidate candidate,
            String originalFilename,
            String contentType,
            String storageReference,
            String extractedText
    ) {
        this.candidate = candidate;
        this.originalFilename = originalFilename;
        this.contentType = contentType;
        this.storageReference = storageReference;
        this.extractedText = extractedText;
    }

    public Candidate getCandidate() {
        return candidate;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public String getContentType() {
        return contentType;
    }

    public String getStorageReference() {
        return storageReference;
    }

    public String getExtractedText() {
        return extractedText;
    }
}
