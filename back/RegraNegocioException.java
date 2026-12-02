// NOVA - Parte A: classe criada na Parte A
package com.ifpr.backend.exception;

// D13 (item 7): representa "regra de negócio violada"; o GlobalExceptionHandler devolve 400 com a mensagem.
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
