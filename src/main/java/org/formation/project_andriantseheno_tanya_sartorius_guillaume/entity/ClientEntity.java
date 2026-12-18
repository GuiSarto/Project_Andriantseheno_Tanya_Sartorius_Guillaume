package org.formation.project_andriantseheno_tanya_sartorius_guillaume.entity;

import jakarta.persistence.*;

@Entity
public class ClientEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;
    private String adresse;
    private String codePostal;
    private String ville;
    private String telephone;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "compte_bancaire_id")
    private CompteBancaireEntity compteBancaire;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "compte_epargne_id")
    private CompteEpargneEntity compteEpargne;

    public ClientEntity() {
    }

    public ClientEntity(Long id, String nom, String prenom, String adresse, String codePostal, String ville, String telephone) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.adresse = adresse;
        this.codePostal = codePostal;
        this.ville = ville;
        this.telephone = telephone;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getCodePostal() {
        return codePostal;
    }

    public void setCodePostal(String codePostal) {
        this.codePostal = codePostal;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public CompteBancaireEntity getCompteBancaire() {
        return compteBancaire;
    }

    public void setCompteBancaire(CompteBancaireEntity compteBancaire) {
        this.compteBancaire = compteBancaire;
    }

    public CompteEpargneEntity getCompteEpargne() {
        return compteEpargne;
    }

    public void setCompteEpargne(CompteEpargneEntity compteEpargne) {
        this.compteEpargne = compteEpargne;
    }
}