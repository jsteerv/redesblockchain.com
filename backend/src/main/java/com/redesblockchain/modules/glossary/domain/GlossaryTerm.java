package com.redesblockchain.modules.glossary.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "glossary_term")
public class GlossaryTerm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 160)
    private String term;

    @Column(nullable = false, unique = true, length = 180)
    private String slug;

    @Column(columnDefinition = "text", nullable = false)
    private String definition;

    protected GlossaryTerm() {
        // Requerido por JPA.
    }

    public GlossaryTerm(String term, String slug, String definition) {
        this.term = term;
        this.slug = slug;
        this.definition = definition;
    }

    public Long getId() {
        return id;
    }

    public String getTerm() {
        return term;
    }

    public String getSlug() {
        return slug;
    }

    public String getDefinition() {
        return definition;
    }
}
