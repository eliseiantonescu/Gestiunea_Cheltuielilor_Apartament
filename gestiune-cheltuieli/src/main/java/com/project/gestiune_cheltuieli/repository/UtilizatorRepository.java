package com.project.gestiune_cheltuieli.repository;

import com.project.gestiune_cheltuieli.model.Utilizator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface UtilizatorRepository extends JpaRepository<Utilizator, Integer> {

    @Query(value = "SELECT * FROM Utilizatori WHERE email = :email", nativeQuery = true)
    Optional<Utilizator> findByEmail(@Param("email") String email);

    // FIND ONE BY ID (Pentru Editare)
    @Query(value = "SELECT * FROM Utilizatori WHERE id_utilizator = :id", nativeQuery = true)
    Optional<Utilizator> gasesteDupaId(@Param("id") Integer id);

    // DELETE
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM Utilizatori WHERE id_utilizator = :id", nativeQuery = true)
    void stergeUtilizatorDupaId(@Param("id") Integer id);

    // INSERT
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO Utilizatori (nume, email, telefon, id_grup) VALUES (:nume, :email, :telefon, :idGrup)", nativeQuery = true)
    void adaugaUtilizatorNou(@Param("nume") String nume,
                             @Param("email") String email,
                             @Param("telefon") String telefon,
                             @Param("idGrup") Integer idGrup);

    // UPDATE (NOU)
    @Modifying
    @Transactional
    @Query(value = "UPDATE Utilizatori SET nume = :nume, email = :email, telefon = :telefon, id_grup = :idGrup WHERE id_utilizator = :id", nativeQuery = true)
    void actualizeazaUtilizator(@Param("id") Integer id,
                                @Param("nume") String nume,
                                @Param("email") String email,
                                @Param("telefon") String telefon,
                                @Param("idGrup") Integer idGrup);
}