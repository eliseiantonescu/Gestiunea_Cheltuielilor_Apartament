package com.project.gestiune_cheltuieli.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "Grupuri") // Numele exact al tabelului din SQL
public class Grup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_grup")
    private Integer idGrup;

    @Column(name = "nume_grup")
    private String numeGrup;

    @Column(name = "descriere")
    private String descriere;
}