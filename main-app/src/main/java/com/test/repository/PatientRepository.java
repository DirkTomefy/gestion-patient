package com.test.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.test.model.Patient;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    List<Patient> findAllByOrderByNomAscPrenomAsc();

    boolean existsByCinAndIdNot(String cin, Long id);

    boolean existsByCin(String cin);

    @Query("""
            SELECT p FROM Patient p
            WHERE :texte IS NULL
               OR LOWER(p.nom)    LIKE LOWER(CONCAT('%', :texte, '%'))
               OR LOWER(p.prenom) LIKE LOWER(CONCAT('%', :texte, '%'))
               OR p.cin LIKE CONCAT('%', :texte, '%')
            ORDER BY p.nom, p.prenom
            """)
    List<Patient> rechercher(@Param("texte") String texte);

    @Query("""
            SELECT p FROM Patient p
            WHERE (:texte IS NULL
                   OR LOWER(p.nom)    LIKE LOWER(CONCAT('%', :texte, '%'))
                   OR LOWER(p.prenom) LIKE LOWER(CONCAT('%', :texte, '%')))
              AND (:sexe IS NULL OR p.sexe = :sexe)
              AND (:cin  IS NULL OR p.cin LIKE CONCAT('%', :cin, '%'))
              AND (:nationalite IS NULL
                   OR LOWER(p.nationalite) LIKE LOWER(CONCAT('%', :nationalite, '%')))
              AND (:neApres IS NULL OR p.dateNaissance >= :neApres)
              AND (:neAvant IS NULL OR p.dateNaissance <= :neAvant)
            ORDER BY p.nom, p.prenom
            """)
    List<Patient> search(@Param("texte") String texte,
                         @Param("sexe") String sexe,
                         @Param("cin") String cin,
                         @Param("nationalite") String nationalite,
                         @Param("neApres") LocalDate neApres,
                         @Param("neAvant") LocalDate neAvant);
}
