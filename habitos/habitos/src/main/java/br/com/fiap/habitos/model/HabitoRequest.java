package br.com.fiap.habitos.model;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Dados de entrada do POST/PUT: sem id, para o cliente não escolher nem sobrescrever registros
public record HabitoRequest(

        // @Size com os mesmos limites das colunas, para barrar antes de chegar no Oracle
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String nome,

        @NotBlank(message = "A descrição é obrigatória")
        @Size(max = 200, message = "A descrição deve ter no máximo 200 caracteres")
        String descricao,

        @NotNull(message = "A data de início é obrigatória")
        LocalDate inicio,

        // Integer (e não int) para que um campo ausente chegue como null e seja rejeitado, em vez de virar 0
        @NotNull(message = "A quantidade de vezes por semana é obrigatória")
        @Min(value = 1, message = "A quantidade de vezes por semana deve ser no mínimo 1")
        @Max(value = 7, message = "A quantidade de vezes por semana deve ser no máximo 7")
        Integer vezesPorSemana) {
}
