package com.concilia.ya.repository;

import com.concilia.ya.entity.SolicitudConciliacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SolicitudConciliacionRepository extends JpaRepository<SolicitudConciliacion, Integer> {
}
