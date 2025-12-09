package com.concilia.ya.repository;

import com.concilia.ya.entity.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Integer> {

    List<Notificacion> findByExpediente_Id(Integer idExpediente);

    List<Notificacion> findByAudiencia_Id(Integer idAudiencia);
}
