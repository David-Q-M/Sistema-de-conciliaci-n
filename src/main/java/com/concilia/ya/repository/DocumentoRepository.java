package com.concilia.ya.repository;

import com.concilia.ya.entity.Documento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentoRepository extends JpaRepository<Documento, Integer> {

    List<Documento> findByExpediente_Id(Integer idExpediente);
}
