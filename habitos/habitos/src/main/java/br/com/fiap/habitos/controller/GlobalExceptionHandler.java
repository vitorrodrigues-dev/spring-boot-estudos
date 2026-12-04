package br.com.fiap.habitos.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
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
}
