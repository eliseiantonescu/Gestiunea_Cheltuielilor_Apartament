package com.project.gestiune_cheltuieli.repository;

import com.project.gestiune_cheltuieli.model.Cheltuieli;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CheltuieliRepository extends JpaRepository<Cheltuieli, Integer> {

    // --- CRUD ---
    @Query(value = "SELECT * FROM Cheltuieli WHERE id_platitor = :idUser", nativeQuery = true)
    List<Cheltuieli> findByIdPlatitor(@Param("idUser") Integer idUser);

    @Query(value = "SELECT * FROM Cheltuieli WHERE id_platitor = :idUser AND data_cheltuiala = :data", nativeQuery = true)
    List<Cheltuieli> findByIdPlatitorAndDate(@Param("idUser") Integer idUser, @Param("data") LocalDate data);

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO Cheltuieli (id_grup, id_platitor, id_categorie, suma_totala, descriere, data_cheltuiala) VALUES (:idGrup, :idPlatitor, :idCategorie, :suma, :descriere, :data)", nativeQuery = true)
    void adaugaCheltuialaNoua(@Param("idGrup") Integer idGrup, @Param("idPlatitor") Integer idPlatitor, @Param("idCategorie") Integer idCategorie, @Param("suma") Double suma, @Param("descriere") String descriere, @Param("data") LocalDate data);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM Cheltuieli WHERE id_cheltuiala = :id", nativeQuery = true)
    void stergeCheltuiala(@Param("id") Integer id);

    @Query(value = "SELECT * FROM Cheltuieli WHERE id_cheltuiala = :id", nativeQuery = true)
    Optional<Cheltuieli> gasesteDupaId(@Param("id") Integer id);

    @Modifying
    @Transactional
    @Query(value = "UPDATE Cheltuieli SET descriere = :descriere, suma_totala = :suma, id_categorie = :idCategorie WHERE id_cheltuiala = :id", nativeQuery = true)
    void actualizeazaCheltuiala(@Param("id") Integer id, @Param("descriere") String descriere, @Param("suma") Double suma, @Param("idCategorie") Integer idCategorie);

    // =========================================================
    //  ZONA DASHBOARD USER (COMPLET: DAT + LUAT)
    // =========================================================

    // 1. Total Cheltuit (Blue)
    @Query(value = "SELECT COALESCE(SUM(suma_totala), 0) FROM Cheltuieli WHERE id_platitor = :idUser", nativeQuery = true)
    Double getTotalCheltuitDeMine(@Param("idUser") Integer idUser);

    // 2. Total Datorii (Yellow) - Bani pe care trebuie să îi DAI
    @Query(value = "SELECT COALESCE(SUM(p.suma_datorata), 0) FROM Participari_Cheltuieli p JOIN Cheltuieli c ON p.id_cheltuiala = c.id_cheltuiala WHERE p.id_utilizator = :idUser AND p.status_plata = 'neplatit' AND c.id_platitor != :idUser", nativeQuery = true)
    Double getTotalDatoriiMele(@Param("idUser") Integer idUser);

    // 3. Detalii Datorii (CUI trebuie să îi dai)
    @Query(value = "SELECT u_creditor.nume, SUM(p.suma_datorata) FROM Participari_Cheltuieli p JOIN Cheltuieli c ON p.id_cheltuiala = c.id_cheltuiala JOIN Utilizatori u_creditor ON c.id_platitor = u_creditor.id_utilizator WHERE p.id_utilizator = :idUser AND p.status_plata = 'neplatit' AND c.id_platitor != :idUser GROUP BY u_creditor.nume", nativeQuery = true)
    List<Object[]> getDatoriiDetaliate(@Param("idUser") Integer idUser);

    // --- 4. NOU: Total De Recuperat (Green) - Bani pe care trebuie să îi PRIMEȘTI ---
    @Query(value = "SELECT COALESCE(SUM(p.suma_datorata), 0) FROM Participari_Cheltuieli p JOIN Cheltuieli c ON p.id_cheltuiala = c.id_cheltuiala WHERE c.id_platitor = :idUser AND p.status_plata = 'neplatit' AND p.id_utilizator != :idUser", nativeQuery = true)
    Double getTotalDeRecuperat(@Param("idUser") Integer idUser);

    // --- 5. NOU: Cine trebuie să îmi dea bani? ---
    @Query(value = "SELECT u_debitor.nume, SUM(p.suma_datorata) FROM Participari_Cheltuieli p JOIN Cheltuieli c ON p.id_cheltuiala = c.id_cheltuiala JOIN Utilizatori u_debitor ON p.id_utilizator = u_debitor.id_utilizator WHERE c.id_platitor = :idUser AND p.status_plata = 'neplatit' AND p.id_utilizator != :idUser GROUP BY u_debitor.nume", nativeQuery = true)
    List<Object[]> getDebitoriDetaliat(@Param("idUser") Integer idUser);


    // =========================================================
    //  ZONA ADMIN
    // =========================================================
    @Query(value = "SELECT g.nume_grup, SUM(c.suma_totala) FROM Cheltuieli c JOIN Grupuri g ON c.id_grup = g.id_grup GROUP BY g.nume_grup", nativeQuery = true)
    List<Object[]> getStatisticiGrupuri();

    @Query(value = "SELECT u.nume, SUM(c.suma_totala) as total FROM Cheltuieli c JOIN Utilizatori u ON c.id_platitor = u.id_utilizator GROUP BY u.nume ORDER BY total DESC", nativeQuery = true)
    List<Object[]> getTopUtilizatori();

    @Query(value = "SELECT c.descriere, cat.nume_categorie, c.suma_totala FROM Cheltuieli c JOIN Categorii_Cheltuieli cat ON c.id_categorie = cat.id_categorie ORDER BY c.suma_totala DESC", nativeQuery = true)
    List<Object[]> getCheltuieliCuCategorie();

    @Query(value = "SELECT u.id_utilizator, u.nume, u.email, u.telefon, g.nume_grup FROM Utilizatori u JOIN Grupuri g ON u.id_grup = g.id_grup", nativeQuery = true)
    List<Object[]> getUtilizatoriCuNumeGrup();

    @Query(value = "SELECT u.nume, SUM(p.suma_datorata) FROM Participari_Cheltuieli p JOIN Utilizatori u ON p.id_utilizator = u.id_utilizator WHERE p.status_plata = 'neplatit' GROUP BY u.nume", nativeQuery = true)
    List<Object[]> getDatoriiPerUser();

    @Query(value = "SELECT u.nume, p.suma, p.data_plata FROM Plati p JOIN Utilizatori u ON p.id_platitor = u.id_utilizator ORDER BY p.data_plata DESC", nativeQuery = true)
    List<Object[]> getIstoricPlati();

    @Query(value = "SELECT u.nume, SUM(c.suma_totala) FROM Cheltuieli c JOIN Utilizatori u ON c.id_platitor = u.id_utilizator GROUP BY u.nume HAVING SUM(c.suma_totala) > (SELECT AVG(suma_totala) FROM Cheltuieli)", nativeQuery = true)
    List<Object[]> getUseriPesteMedie();

    @Query(value = "SELECT nume_grup FROM Grupuri WHERE id_grup NOT IN (SELECT DISTINCT id_grup FROM Cheltuieli)", nativeQuery = true)
    List<String> getGrupuriFaraCheltuieli();

    @Query(value = "SELECT description, amount FROM (SELECT c.descriere as description, c.suma_totala as amount, ROW_NUMBER() OVER (PARTITION BY c.id_categorie ORDER BY c.suma_totala DESC) as rn FROM Cheltuieli c) as temp WHERE rn = 1", nativeQuery = true)
    List<Object[]> getMaxPerCategorie();

    @Query(value = "SELECT u.nume, (SELECT SUM(suma_datorata) FROM Participari_Cheltuieli WHERE id_utilizator = u.id_utilizator AND status_plata='neplatit') as datorie FROM Utilizatori u WHERE (SELECT SUM(suma_datorata) FROM Participari_Cheltuieli WHERE id_utilizator = u.id_utilizator AND status_plata='neplatit') > :limita", nativeQuery = true)
    List<Object[]> getUseriCuDatoriiMari(@Param("limita") Double limita);

    // 1. Găsește toți colegii din același apartament
    @Query(value = "SELECT * FROM Utilizatori WHERE id_grup = :idGrup", nativeQuery = true)
    List<com.project.gestiune_cheltuieli.model.Utilizator> gasesteUseriDinGrup(@Param("idGrup") Integer idGrup);

    // 2. Găsește ID-ul ultimei cheltuieli adăugate
    @Query(value = "SELECT MAX(id_cheltuiala) FROM Cheltuieli", nativeQuery = true)
    Integer getLastCheltuialaId();

    // 3. Adaugă datoria pentru un coleg
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO Participari_Cheltuieli (id_cheltuiala, id_utilizator, suma_datorata, status_plata) VALUES (:idCheltuiala, :idUser, :suma, 'neplatit')", nativeQuery = true)
    void adaugaParticipare(@Param("idCheltuiala") Integer idCheltuiala, @Param("idUser") Integer idUser, @Param("suma") Double suma);
}