package com.concilia.ya.repository;

import com.concilia.ya.entity.DesignacionConciliador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DesignacionConciliadorRepository extends JpaRepository<DesignacionConciliador, Integer> {

    List<DesignacionConciliador> findByConciliador_Id(Integer idConciliador);

    List<DesignacionConciliador> findByConciliador_IdAndEstado(Integer idConciliador, String estado);
}
