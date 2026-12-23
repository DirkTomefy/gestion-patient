package com.test.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.test.model.Consultation;

@Repository
public interface ConsultationRepository extends JpaRepository<Consultation, Long> {
    List<Consultation> findAllByOrderByDateHeureDesc();

    List<Consultation> findByPatientId(Long patientId);

    List<Consultation> findByPatientIdOrderByDateHeureDescIdDesc(Long patientId);

    @Query("SELECT c.patient.id, COUNT(c) FROM Consultation c GROUP BY c.patient.id")
    List<Object[]> compterParPatient();
}
