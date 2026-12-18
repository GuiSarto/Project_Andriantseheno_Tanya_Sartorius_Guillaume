package org.formation.project_andriantseheno_tanya_sartorius_guillaume.entity;

import jakarta.persistence.*;

@Entity
public class CarteBancaireEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numeroCarte;

    @Enumerated(EnumType.STRING)
    private TypeCarte type;

    private boolean active;

    public CarteBancaireEntity() {
    }

    public CarteBancaireEntity(Long id, String numeroCarte, TypeCarte type, boolean active) {
        this.id = id;
        this.numeroCarte = numeroCarte;
        this.type = type;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroCarte() {
        return numeroCarte;
    }

    public void setNumeroCarte(String numeroCarte) {
        this.numeroCarte = numeroCarte;
    }

    public TypeCarte getType() {
        return type;
    }

    public void setType(TypeCarte type) {
        this.type = type;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}