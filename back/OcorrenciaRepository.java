// NOVA - Parte B: arquivo criado na Parte B (ocorrências)
package com.ifpr.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ifpr.backend.model.Entrega;
import com.ifpr.backend.model.Ocorrencia;

public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, Long> {

    List<Ocorrencia> findByEntregaOrderByDataHoraDescIdDesc(Entrega entrega);

    Optional<Ocorrencia> findByIdAndEntrega(Long id, Entrega entrega);

    void deleteByEntrega(Entrega entrega);
}
