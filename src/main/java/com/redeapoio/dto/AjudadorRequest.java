package com.redeapoio.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record AjudadorRequest(
        @NotBlank(message = "nomeCompleto é obrigatório") String nomeCompleto,
        @NotBlank(message = "cpf é obrigatório")
        @Pattern(regexp = "\\d{11}", message = "cpf deve conter 11 dígitos numéricos") String cpf,
        @NotNull(message = "dataNascimento é obrigatória") LocalDate dataNascimento,
        @NotBlank(message = "telefone é obrigatório") String telefone,
        @NotBlank(message = "endereco é obrigatório") String endereco,
        String disponibilidade
) {
}
