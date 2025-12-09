package com.concilia.ya.repository;

import com.concilia.ya.entity.Audiencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AudienciaRepository extends JpaRepository<Audiencia, Integer> {

    List<Audiencia> findByExpediente_Id(Integer idExpediente);

    List<Audiencia> findByConciliador_Id(Integer idConciliador);
}
