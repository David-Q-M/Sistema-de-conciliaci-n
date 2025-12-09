package com.concilia.ya.repository;

import com.concilia.ya.entity.ParteExpediente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParteExpedienteRepository extends JpaRepository<ParteExpediente, Integer> {
	
	List<ParteExpediente> findByExpediente_Id(Integer idExpediente);

    List<ParteExpediente> findByExpediente_IdAndTipoParte(Integer idExpediente, String tipoParte);
    
    List<ParteExpediente> findByUsuario_IdAndTipoParte(Integer idUsuario, String tipoParte);
}
