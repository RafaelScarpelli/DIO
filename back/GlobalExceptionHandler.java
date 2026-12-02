// ALTERADA - Parte A: arquivo que já existia, alterado na Parte A (comentários Dx explicam cada correção)
package com.ifpr.backend.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AsyncRequestTimeoutException.class)
    public void tratarFimDoStream() {
    }

    // D13 (item 7): antes toda RuntimeException virava 404. Agora há um handler para cada situação.
    // Registro inexistente: 404.
    @ExceptionHandler(NaoEncontradoException.class)
    public ResponseEntity<ErroResposta> tratarNaoEncontrado(NaoEncontradoException ex) {
        return montar(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // D13 (item 7): regra de negócio violada: 400 com a mensagem.
    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResposta> tratarRegraNegocio(RegraNegocioException ex) {
        return montar(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // D13 (item 7): email ou senha errados: 401 (antes voltava 404).
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErroResposta> tratarAutenticacao(AuthenticationException ex) {
        return montar(HttpStatus.UNAUTHORIZED, "Email ou senha inválidos");
    }

    // D13 (item 7): logado mas sem permissão (não é dono ou não é ADMIN): 403.
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroResposta> tratarAcessoNegado(AccessDeniedException ex) {
        return montar(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    // D13 (item 7): parâmetro inválido (ex.: status=XYZ) ou JSON mal formado: 400.
    @ExceptionHandler({ MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class })
    public ResponseEntity<ErroResposta> tratarRequisicaoInvalida(Exception ex) {
        return montar(HttpStatus.BAD_REQUEST, "Requisição inválida: verifique os dados enviados");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> tratarValidacao(MethodArgumentNotValidException ex) {
        String mensagem = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(erro -> erro.getDefaultMessage())
                .orElse("Dados inválidos");
        return montar(HttpStatus.BAD_REQUEST, mensagem);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResposta> tratarException(Exception ex) {
        return montar(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno do servidor");
    }

    private ResponseEntity<ErroResposta> montar(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(new ErroResposta(status.value(), mensagem, LocalDateTime.now()));
    }
}
