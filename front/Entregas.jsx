// ALTERADA - Parte B: arquivo que já existia, alterado na Parte B (comentários "Parte B:" explicam cada trecho)
import React, { useCallback, useEffect, useState } from 'react';
import { Card } from 'primereact/card';
import { InputText } from 'primereact/inputtext';
import { InputNumber } from 'primereact/inputnumber';
import { Button } from 'primereact/button';
import { Message } from 'primereact/message';
import AppMenu from '../../components/AppMenu/AppMenu';
import TabelaEntregas from '../../components/TabelaEntregas/TabelaEntregas';
import IndicadorTempoReal from '../../components/IndicadorTempoReal/IndicadorTempoReal';
// Parte B: import da nova janela de ocorrências.
import DialogOcorrencias from '../../components/DialogOcorrencias/DialogOcorrencias';
import useTempoReal from '../../hooks/useTempoReal';
import EntregaService from '../../services/EntregaService';
import './Entregas.css';

const entregaService = new EntregaService();

const PESO_MAXIMO_KG = 30;

const PROXIMO_STATUS = {
  PENDENTE: { status: 'EM_ROTA', rotulo: 'Saiu para entrega', icone: 'pi pi-send' },
  EM_ROTA: { status: 'ENTREGUE', rotulo: 'Confirmar entrega', icone: 'pi pi-check' },
};

const vazio = { id: null, descricao: '', destino: '', peso: null, valorFrete: null };

const Entregas = () => {
  const [entregas, setEntregas] = useState([]);
  const [form, setForm] = useState(vazio);
  const [erro, setErro] = useState('');
  const [carregando, setCarregando] = useState(false);
  // Parte B: entrega cuja janela de ocorrências está aberta (null = janela fechada).
  const [entregaOcorrencias, setEntregaOcorrencias] = useState(null);

  const carregar = useCallback(async () => {
    try {
      const resposta = await entregaService.buscarTodos();
      setEntregas(resposta.data);
    } catch (erroCarregar) {
      setErro('Não foi possível carregar as entregas.');
    }
  }, []);

  useEffect(() => {
    carregar();
  }, [carregar]);

  const conectado = useTempoReal(carregar);

  const validarFormulario = () => {
    if (!form.descricao.trim()) {
      return 'Informe a descrição da entrega.';
    }
    if (!form.destino.trim()) {
      return 'Informe o destino da entrega.';
    }
    if (!form.peso || form.peso <= 0) {
      return 'O peso precisa ser maior que zero.';
    }
    if (form.peso > PESO_MAXIMO_KG) {
      return `O peso máximo permitido é ${PESO_MAXIMO_KG} kg.`;
    }
    if (!form.valorFrete || form.valorFrete <= 0) {
      return 'O valor do frete precisa ser maior que zero.';
    }
    return '';
  };

  const salvar = async (event) => {
    event.preventDefault();
    setErro('');

    const mensagem = validarFormulario();
    if (mensagem) {
      setErro(mensagem);
      return;
    }

    const dados = {
      id: form.id,
      descricao: form.descricao.trim(),
      destino: form.destino.trim(),
      peso: form.peso,
      valorFrete: form.valorFrete,
    };

    setCarregando(true);
    try {
      if (form.id) {
        await entregaService.alterar(dados);
      } else {
        await entregaService.inserir(dados);
      }
      setForm(vazio);
      await carregar();
    } catch (erroSalvar) {
      setErro(erroSalvar?.response?.data?.mensagem || 'Não foi possível salvar a entrega.');
    } finally {
      setCarregando(false);
    }
  };

  const editar = (entrega) => {
    setErro('');
    setForm({
      id: entrega.id,
      descricao: entrega.descricao || '',
      destino: entrega.destino || '',
      peso: entrega.peso,
      valorFrete: entrega.valorFrete,
    });
  };

  const excluir = async (entrega) => {
    setErro('');
    try {
      await entregaService.excluir(entrega.id);
      await carregar();
    } catch (erroExcluir) {
      setErro(erroExcluir?.response?.data?.mensagem || 'Não foi possível excluir a entrega.');
    }
  };

  const avancarStatus = async (entrega) => {
    setErro('');
    try {
      await entregaService.alterarStatus(entrega.id, PROXIMO_STATUS[entrega.status].status);
      await carregar();
    } catch (erroStatus) {
      setErro('Não foi possível alterar o status da entrega.');
    }
  };

  const colunaAcoes = (linha) => {
    // Parte B: antes a coluna devolvia null para ENTREGUE. Agora o botão Ocorrências aparece em todas as linhas
    // (dá para ver o histórico de uma entrega entregue); editar e excluir continuam escondidos para ENTREGUE.
    const podeEditar = linha.status !== 'ENTREGUE';
    const proximo = PROXIMO_STATUS[linha.status];
    return (
      <div className="acoes-tabela">
        {/* Parte B: botão que abre a janela de ocorrências desta entrega */}
        <Button
          icon="pi pi-exclamation-triangle"
          rounded
          text
          severity="warning"
          tooltip="Ocorrências"
          onClick={() => setEntregaOcorrencias(linha)}
        />
        {podeEditar && <Button icon="pi pi-pencil" rounded text tooltip="Editar" onClick={() => editar(linha)} />}
        {podeEditar && (
          <Button icon="pi pi-trash" rounded text severity="danger" tooltip="Excluir" onClick={() => excluir(linha)} />
        )}
        {proximo && (
          <Button
            icon={proximo.icone}
            rounded
            text
            severity="success"
            tooltip={proximo.rotulo}
            onClick={() => avancarStatus(linha)}
          />
        )}
      </div>
    );
  };

  return (
    <div className="pagina-entregas">
      <AppMenu />
      <div className="conteudo-entregas">
        <Card title={form.id ? `Editar entrega #${form.id}` : 'Nova entrega'}>
          <form onSubmit={salvar} className="formulario-entrega">
            <div className="campo">
              <label htmlFor="descricao">Descrição</label>
              <InputText
                id="descricao"
                value={form.descricao}
                onChange={(e) => setForm({ ...form, descricao: e.target.value })}
              />
            </div>

            <div className="campo">
              <label htmlFor="destino">Destino</label>
              <InputText
                id="destino"
                value={form.destino}
                onChange={(e) => setForm({ ...form, destino: e.target.value })}
              />
            </div>

            <div className="campo">
              <label htmlFor="peso">Peso (kg)</label>
              <InputNumber
                inputId="peso"
                value={form.peso}
                onValueChange={(e) => setForm({ ...form, peso: e.value })}
                minFractionDigits={1}
                maxFractionDigits={2}
                locale="pt-BR"
                suffix=" kg"
              />
            </div>

            <div className="campo">
              <label htmlFor="valorFrete">Valor do frete</label>
              <InputNumber
                inputId="valorFrete"
                value={form.valorFrete}
                onValueChange={(e) => setForm({ ...form, valorFrete: e.value })}
                mode="currency"
                currency="BRL"
                locale="pt-BR"
              />
            </div>

            <div className="acoes-formulario">
              <Button type="submit" label={form.id ? 'Salvar' : 'Adicionar'} loading={carregando} />
              {form.id && (
                <Button type="button" label="Cancelar" severity="secondary" outlined onClick={() => setForm(vazio)} />
              )}
            </div>
          </form>

          {erro && <Message severity="error" text={erro} className="w-full" style={{ marginTop: 16 }} />}
        </Card>

        <Card title="Minhas entregas">
          <div className="barra-tabela">
            <IndicadorTempoReal conectado={conectado} />
          </div>
          <TabelaEntregas entregas={entregas} acoes={colunaAcoes} />
        </Card>

        {/* Parte B: janela de ocorrências; fecha quando a entrega volta a ser null */}
        <DialogOcorrencias entrega={entregaOcorrencias} aoFechar={() => setEntregaOcorrencias(null)} />
      </div>
    </div>
  );
};

export default Entregas;
