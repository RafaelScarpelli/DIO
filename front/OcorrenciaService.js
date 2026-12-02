// NOVA - Parte B: arquivo criado na Parte B (ocorrências)
import BaseService from './BaseService';

class OcorrenciaService extends BaseService {
  constructor(idEntrega) {
    super(`/entrega/${idEntrega}/ocorrencia`);
  }

  async alterar(dados) {
    const resposta = await this.api.put(`${this.endPoint}/${dados.id}`, dados);
    return resposta;
  }
}

export default OcorrenciaService;
