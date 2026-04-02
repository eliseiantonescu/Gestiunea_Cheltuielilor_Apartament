package com.project.gestiune_cheltuieli.repository;

import com.project.gestiune_cheltuieli.model.Grup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface GrupRepository extends JpaRepository<Grup, Integer> {

    @Query(value = "SELECT * FROM Grupuri WHERE id_grup = :id", nativeQuery = true)
    Optional<Grup> gasesteGrupDupaId(@Param("id") Integer id);

    // INSERT
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO Grupuri (nume_grup, descriere) VALUES (:nume, :descriere)", nativeQuery = true)
    void adaugaGrupNou(@Param("nume") String nume, @Param("descriere") String descriere);

    // DELETE
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM Grupuri WHERE id_grup = :id", nativeQuery = true)
    void stergeGrup(@Param("id") Integer id);

    // UPDATE
    @Modifying
    @Transactional
    @Query(value = "UPDATE Grupuri SET nume_grup = :nume, descriere = :descriere WHERE id_grup = :id", nativeQuery = true)
    void actualizeazaGrup(@Param("id") Integer id, @Param("nume") String nume, @Param("descriere") String descriere);
}