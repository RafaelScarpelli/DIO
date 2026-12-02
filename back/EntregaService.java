// ALTERADA - Parte A e Parte B: arquivo que já existia, alterado nas duas partes (comentários Dx = Parte A, "Parte B:" = Parte B)
package com.ifpr.backend.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
// Parte B (R7): import novo para o @Transactional do remover.
import org.springframework.transaction.annotation.Transactional;

import com.ifpr.backend.exception.NaoEncontradoException;
import com.ifpr.backend.exception.RegraNegocioException;
import com.ifpr.backend.model.Entrega;
import com.ifpr.backend.model.StatusEntrega;
import com.ifpr.backend.model.Usuario;
import com.ifpr.backend.repository.EntregaRepository;
// Parte B (R7): import novo do repository de ocorrências.
import com.ifpr.backend.repository.OcorrenciaRepository;
import com.ifpr.backend.security.AuthUsuarioProvider;

@Service
public class EntregaService {

    @Autowired
    private EntregaRepository repository;

    // Parte B (R7): usado para apagar as ocorrências antes de apagar a entrega.
    @Autowired
    private OcorrenciaRepository ocorrenciaRepository;

    @Autowired
    private AuthUsuarioProvider authUsuarioProvider;

    @Autowired
    private EntregaEventosService eventos;

    public List<Entrega> listarMinhasEntregas() {
        return repository.findByUsuarioOrderByIdDesc(authUsuarioProvider.getUsuarioAutenticado());
    }

    public List<Entrega> listarTodas() {
        return repository.findAllByOrderByIdDesc();
    }

    // D1 (item 1): a busca por id passa a checar se o usuário é dono da entrega ou ADMIN.
    public Entrega buscarPorId(Long id) {
        return buscarComPermissao(id);
    }

    public Entrega inserir(Entrega entrega) {
        // D6 (item 3): ignora o id do corpo; senão o save sobrescreveria uma entrega existente.
        entrega.setId(null);
        // D5 (item 3): o dono é sempre o usuário logado, nunca o usuario enviado no corpo.
        entrega.setUsuario(authUsuarioProvider.getUsuarioAutenticado());
        // D3 (item 2): toda entrega nasce PENDENTE, o status do corpo é ignorado.
        entrega.setStatus(StatusEntrega.PENDENTE);
        entrega.setDataCadastro(LocalDateTime.now());
        Entrega salva = repository.save(entrega);
        eventos.notificar(salva.getUsuario().getId(), "inserida");
        return salva;
    }

    public Entrega alterar(Entrega entrega) {
        if (entrega.getId() == null) {
            throw new RegraNegocioException("Informe o id da entrega");
        }
        // D1 (item 1): só o dono ou ADMIN pode alterar.
        Entrega entregaDB = buscarComPermissao(entrega.getId());
        // D4 (item 2): entrega ENTREGUE não pode ser alterada.
        validarNaoEntregue(entregaDB);
        entregaDB.setDescricao(entrega.getDescricao());
        entregaDB.setDestino(entrega.getDestino());
        entregaDB.setPeso(entrega.getPeso());
        entregaDB.setValorFrete(entrega.getValorFrete());
        // D3 (item 2): o status não é mais copiado do corpo; ele só muda pelo PATCH /{id}/status.
        Entrega salva = repository.save(entregaDB);
        eventos.notificar(salva.getUsuario().getId(), "alterada");
        return salva;
    }

    // D9 (item 5): regra do fluxo PENDENTE -> EM_ROTA -> ENTREGUE, que antes estava no controller.
    // D1 (item 1): também passou a checar o dono, e a transição inválida devolve 400 com mensagem (D13).
    public Entrega alterarStatus(Long id, StatusEntrega novoStatus) {
        Entrega entrega = buscarComPermissao(id);
        StatusEntrega atual = entrega.getStatus();
        boolean transicaoValida = (atual == StatusEntrega.PENDENTE && novoStatus == StatusEntrega.EM_ROTA)
                || (atual == StatusEntrega.EM_ROTA && novoStatus == StatusEntrega.ENTREGUE);
        if (!transicaoValida) {
            throw new RegraNegocioException("Não é possível mudar o status de " + atual + " para " + novoStatus);
        }
        entrega.setStatus(novoStatus);
        Entrega salva = repository.save(entrega);
        eventos.notificar(salva.getUsuario().getId(), "status");
        return salva;
    }

    // D1 (item 1) e D4 (item 2): só o dono ou ADMIN remove, e entrega ENTREGUE não pode ser removida.
    // Parte B (R7): @Transactional porque o deleteByEntrega precisa de transação;
    // se algo falhar no meio, nada é apagado.
    @Transactional
    public void remover(Long id) {
        Entrega entrega = buscarComPermissao(id);
        validarNaoEntregue(entrega);
        // Parte B (R7): apaga as ocorrências da entrega primeiro; senão a chave estrangeira impede excluir a entrega.
        ocorrenciaRepository.deleteByEntrega(entrega);
        repository.delete(entrega);
        eventos.notificar(entrega.getUsuario().getId(), "removida");
    }

    // D1 (item 1): 404 se a entrega não existe, 403 se o usuário não é o dono nem ADMIN.
    private Entrega buscarComPermissao(Long id) {
        Entrega entrega = repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Entrega não encontrada"));
        Usuario logado = authUsuarioProvider.getUsuarioAutenticado();
        boolean admin = logado.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ADMIN"));
        if (!admin && !entrega.getUsuario().getId().equals(logado.getId())) {
            throw new AccessDeniedException("Você não tem permissão para acessar esta entrega");
        }
        return entrega;
    }

    // D4 (item 2): a tela esconde editar/excluir de entrega ENTREGUE; agora a API também bloqueia.
    private void validarNaoEntregue(Entrega entrega) {
        if (entrega.getStatus() == StatusEntrega.ENTREGUE) {
            throw new RegraNegocioException("Entrega já entregue não pode ser alterada nem excluída");
        }
    }
}
