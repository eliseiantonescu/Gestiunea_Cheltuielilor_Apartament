package com.project.gestiune_cheltuieli.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "Utilizatori") // Numele exact al tabelului tău
public class Utilizator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_utilizator")
    private Integer idUtilizator;

    @Column(name = "id_grup")
    private Integer idGrup;

    @Column(name = "nume")
    private String nume;

    @Column(name = "email")
    private String email;

    @Column(name = "telefon")
    private String telefon;
}