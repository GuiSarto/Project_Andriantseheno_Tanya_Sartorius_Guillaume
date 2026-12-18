package org.formation.project_andriantseheno_tanya_sartorius_guillaume.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class OperationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TypeOperation type;

    private double montant;
    private LocalDateTime dateOperation;

    public OperationEntity() {
    }

    public OperationEntity(Long id, TypeOperation type, double montant, LocalDateTime dateOperation) {
        this.id = id;
        this.type = type;
        this.montant = montant;
        this.dateOperation = dateOperation;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TypeOperation getType() {
        return type;
    }

    public void setType(TypeOperation type) {
        this.type = type;
    }

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public LocalDateTime getDateOperation() {
        return dateOperation;
    }

    public void setDateOperation(LocalDateTime dateOperation) {
        this.dateOperation = dateOperation;
    }
}