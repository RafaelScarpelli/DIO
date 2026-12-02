// NOVA - Parte B: arquivo criado na Parte B (ocorrências)
package com.ifpr.backend.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ifpr.backend.exception.NaoEncontradoException;
import com.ifpr.backend.exception.RegraNegocioException;
import com.ifpr.backend.model.Entrega;
import com.ifpr.backend.model.Ocorrencia;
import com.ifpr.backend.model.StatusEntrega;
import com.ifpr.backend.repository.OcorrenciaRepository;
import com.ifpr.backend.security.AuthUsuarioProvider;

@Service
public class OcorrenciaService {

    @Autowired
    private OcorrenciaRepository repository;

    @Autowired
    private EntregaService entregaService;

    @Autowired
    private AuthUsuarioProvider authUsuarioProvider;

    public List<Ocorrencia> listar(Long idEntrega) {
        Entrega entrega = entregaService.buscarPorId(idEntrega);
        return repository.findByEntregaOrderByDataHoraDescIdDesc(entrega);
    }

    public Ocorrencia inserir(Long idEntrega, Ocorrencia ocorrencia) {
        Entrega entrega = entregaService.buscarPorId(idEntrega);
        if (entrega.getStatus() != StatusEntrega.EM_ROTA) {
            throw new RegraNegocioException("Só é possível registrar ocorrência em entrega com status EM_ROTA");
        }
        ocorrencia.setId(null);
        ocorrencia.setEntrega(entrega);
        ocorrencia.setUsuario(authUsuarioProvider.getUsuarioAutenticado());
        ocorrencia.setDataHora(LocalDateTime.now());
        return repository.save(ocorrencia);
    }

    public Ocorrencia alterar(Long idEntrega, Long id, Ocorrencia dados) {
        Entrega entrega = entregaService.buscarPorId(idEntrega);
        Ocorrencia ocorrencia = buscarDaEntrega(entrega, id);
        validarEntregaNaoEntregue(entrega);
        ocorrencia.setTipo(dados.getTipo());
        ocorrencia.setDescricao(dados.getDescricao());
        return repository.save(ocorrencia);
    }

    public void remover(Long idEntrega, Long id) {
        Entrega entrega = entregaService.buscarPorId(idEntrega);
        Ocorrencia ocorrencia = buscarDaEntrega(entrega, id);
        validarEntregaNaoEntregue(entrega);
        repository.delete(ocorrencia);
    }

    private Ocorrencia buscarDaEntrega(Entrega entrega, Long id) {
        return repository.findByIdAndEntrega(id, entrega)
                .orElseThrow(() -> new NaoEncontradoException("Ocorrência não encontrada nesta entrega"));
    }

    private void validarEntregaNaoEntregue(Entrega entrega) {
        if (entrega.getStatus() == StatusEntrega.ENTREGUE) {
            throw new RegraNegocioException("Ocorrências de uma entrega já entregue não podem ser alteradas nem excluídas");
        }
    }
}
