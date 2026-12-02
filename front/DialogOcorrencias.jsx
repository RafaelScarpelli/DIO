// NOVA - Parte B: arquivo criado na Parte B (ocorrências)
import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { Dialog } from 'primereact/dialog';
import { DataTable } from 'primereact/datatable';
import { Column } from 'primereact/column';
import { Dropdown } from 'primereact/dropdown';
import { InputTextarea } from 'primereact/inputtextarea';
import { Button } from 'primereact/button';
import { Message } from 'primereact/message';
import StatusEntregaTag from '../StatusEntregaTag/StatusEntregaTag';
import OcorrenciaService from '../../services/OcorrenciaService';
import { formatarDataHora } from '../../utils/formatadores';
import './DialogOcorrencias.css';

const TIPOS = [
  { value: 'DESTINATARIO_AUSENTE', label: 'Destinatário ausente' },
  { value: 'ENDERECO_NAO_ENCONTRADO', label: 'Endereço não encontrado' },
  { value: 'RECUSADA', label: 'Recusada' },
  { value: 'AVARIA', label: 'Avaria' },
  { value: 'OUTRA', label: 'Outra' },
];

const rotuloTipo = (tipo) => TIPOS.find((t) => t.value === tipo)?.label || tipo;

const vazio = { id: null, tipo: null, descricao: '' };

const DialogOcorrencias = ({ entrega, aoFechar }) => {
  const service = useMemo(() => (entrega ? new OcorrenciaService(entrega.id) : null), [entrega]);
  const [ocorrencias, setOcorrencias] = useState([]);
  const [form, setForm] = useState(vazio);
  const [erro, setErro] = useState('');
  const [carregando, setCarregando] = useState(false);

  const carregar = useCallback(async () => {
    if (!service) {
      return;
    }
    try {
      const resposta = await service.buscarTodos();
      setOcorrencias(resposta.data);
    } catch (e) {
      setErro(e?.response?.data?.mensagem || 'Não foi possível carregar as ocorrências.');
    }
  }, [service]);

  useEffect(() => {
    setForm(vazio);
    setErro('');
    setOcorrencias([]);
    carregar();
  }, [carregar]);

  const salvar = async (event) => {
    event.preventDefault();
    setErro('');
    setCarregando(true);
    try {
      if (form.id) {
        await service.alterar(form);
      } else {
        await service.inserir(form);
      }
      setForm(vazio);
      await carregar();
    } catch (e) {
      setErro(e?.response?.data?.mensagem || 'Não foi possível salvar a ocorrência.');
    } finally {
      setCarregando(false);
    }
  };

  const excluir = async (ocorrencia) => {
    setErro('');
    try {
      await service.excluir(ocorrencia.id);
      await carregar();
    } catch (e) {
      setErro(e?.response?.data?.mensagem || 'Não foi possível excluir a ocorrência.');
    }
  };

  const colunaAcoes = (linha) => (
    <div className="acoes-tabela">
      <Button
        icon="pi pi-pencil"
        rounded
        text
        tooltip="Editar"
        onClick={() => setForm({ id: linha.id, tipo: linha.tipo, descricao: linha.descricao })}
      />
      <Button icon="pi pi-trash" rounded text severity="danger" tooltip="Excluir" onClick={() => excluir(linha)} />
    </div>
  );

  return (
    <Dialog
      header={
        entrega && (
          <span className="titulo-ocorrencias">
            Ocorrências da entrega #{entrega.id} ({entrega.descricao}) <StatusEntregaTag status={entrega.status} />
          </span>
        )
      }
      visible={Boolean(entrega)}
      onHide={aoFechar}
      style={{ width: 'min(900px, 95vw)' }}
    >
      <form onSubmit={salvar} className="formulario-ocorrencia">
        <div className="campo">
          <label htmlFor="tipo">Tipo</label>
          <Dropdown
            inputId="tipo"
            value={form.tipo}
            options={TIPOS}
            onChange={(e) => setForm({ ...form, tipo: e.value })}
            placeholder="Selecione"
          />
        </div>
        <div className="campo campo-descricao">
          <label htmlFor="descricao-ocorrencia">Descrição</label>
          <InputTextarea
            id="descricao-ocorrencia"
            value={form.descricao}
            onChange={(e) => setForm({ ...form, descricao: e.target.value })}
            rows={3}
          />
        </div>
        <div className="acoes-formulario">
          <Button type="submit" label={form.id ? 'Salvar' : 'Registrar'} loading={carregando} />
          {form.id && (
            <Button type="button" label="Cancelar" severity="secondary" outlined onClick={() => setForm(vazio)} />
          )}
        </div>
      </form>

      {erro && <Message severity="error" text={erro} className="w-full" style={{ margin: '16px 0' }} />}

      <DataTable value={ocorrencias} emptyMessage="Nenhuma ocorrência registrada." stripedRows size="small">
        <Column header="Data/hora" body={(linha) => formatarDataHora(linha.dataHora)} />
        <Column header="Tipo" body={(linha) => rotuloTipo(linha.tipo)} />
        <Column field="descricao" header="Descrição" />
        <Column header="Registrada por" body={(linha) => linha.usuario?.nome} />
        <Column header="Ações" body={colunaAcoes} />
      </DataTable>
    </Dialog>
  );
};

export default DialogOcorrencias;
