package br.com.fiap.habitos.service;

// Exceção de negócio: o service não conhece HTTP, quem traduz para 404 é o GlobalExceptionHandler
public class HabitoNaoEncontradoException extends RuntimeException {

    public HabitoNaoEncontradoException(Long id) {
        super("Hábito com id " + id + " não encontrado");
    }
}
