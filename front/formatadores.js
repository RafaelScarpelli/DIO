// ALTERADA - Parte B: arquivo que já existia, alterado na Parte B (comentários "Parte B:" explicam cada trecho)
export const formatarMoeda = (valor) =>
  Number(valor || 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });

export const formatarPeso = (peso) =>
  `${Number(peso || 0).toLocaleString('pt-BR', { maximumFractionDigits: 2 })} kg`;

// Parte B: formata a dataHora da ocorrência, ex.: 01/12/2026, 19:45.
export const formatarDataHora = (valor) =>
  valor ? new Date(valor).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' }) : '';
