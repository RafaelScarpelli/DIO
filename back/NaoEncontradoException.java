// NOVA - Parte A: classe criada na Parte A
package com.ifpr.backend.exception;

// D13 (item 7): representa "registro não existe"; o GlobalExceptionHandler devolve 404.
public class NaoEncontradoException extends RuntimeException {
    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
