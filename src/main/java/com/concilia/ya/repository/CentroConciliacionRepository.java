package com.concilia.ya.repository;

import com.concilia.ya.entity.CentroConciliacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CentroConciliacionRepository extends JpaRepository<CentroConciliacion, Integer> {
}
