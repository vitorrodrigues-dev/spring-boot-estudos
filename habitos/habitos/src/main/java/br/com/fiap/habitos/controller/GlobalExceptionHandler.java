package br.com.fiap.habitos.controller;

import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import br.com.fiap.habitos.service.HabitoNaoEncontradoException;

// Centraliza a conversão de exceções em respostas HTTP no formato ProblemDetail (RFC 9457)
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(HabitoNaoEncontradoException.class)
    public ProblemDetail tratarHabitoNaoEncontrado(HabitoNaoEncontradoException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problema.setTitle("Hábito não encontrado");
        return problema;
    }

    // Disparada pelo @Valid: devolve 400 com cada campo inválido e o motivo, para o cliente saber o que corrigir
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail tratarDadosInvalidos(MethodArgumentNotValidException ex) {
        // TreeMap: campos em ordem alfabética, resposta sempre na mesma ordem
        Map<String, String> campos = new TreeMap<>();
        for (FieldError erro : ex.getBindingResult().getFieldErrors()) {
            campos.putIfAbsent(erro.getField(), erro.getDefaultMessage());
        }

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Um ou mais campos estão inválidos");
        problema.setTitle("Dados inválidos");
        problema.setProperty("campos", campos);
        return problema;
    }
}
