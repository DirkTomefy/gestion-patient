package com.test.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.test.model.MenuDynamique;

@Repository
public interface MenuDynamiqueRepository extends JpaRepository<MenuDynamique, Long> {

    @Query("""
            SELECT DISTINCT m FROM UserMenu um
            JOIN um.menu m
            LEFT JOIN FETCH m.parent
            LEFT JOIN um.role r
            LEFT JOIN um.utilisateur u
            WHERE (r IS NULL AND u IS NULL)
               OR (:role IS NOT NULL AND r.code = :role)
               OR (:idUtilisateur IS NOT NULL AND u.id = :idUtilisateur)
            ORDER BY m.niveau, m.ordre, m.libelle
            """)
    List<MenuDynamique> findVisibles(@Param("role") String role,
                                     @Param("idUtilisateur") Long idUtilisateur);
}
