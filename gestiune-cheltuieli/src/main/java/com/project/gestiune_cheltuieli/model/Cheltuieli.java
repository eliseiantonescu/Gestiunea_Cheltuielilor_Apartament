package com.project.gestiune_cheltuieli.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "Cheltuieli") // Numele exact din SQL Server
public class Cheltuieli {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cheltuiala")
    private Integer idCheltuiala;

    @Column(name = "id_grup")
    private Integer idGrup;

    @Column(name = "id_platitor") // Cine a plătit (ex: Ion)
    private Integer idPlatitor;

    @Column(name = "id_categorie")
    private Integer idCategorie;

    @Column(name = "suma_totala")
    private Double sumaTotala;

    @Column(name = "descriere")
    private String descriere;

    @Column(name = "data_cheltuiala")
    private LocalDate dataCheltuiala;
}