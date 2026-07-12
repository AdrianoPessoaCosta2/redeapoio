package com.redeapoio.dto;

import com.redeapoio.model.NivelUrgencia;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SolicitacaoAjudaRequest(
        @NotNull(message = "pacienteId é obrigatório") Long pacienteId,
        @NotBlank(message = "titulo é obrigatório") String titulo,
        @NotBlank(message = "descricao é obrigatória") String descricao,
        @NotBlank(message = "categoria é obrigatória") String categoria,
        @NotNull(message = "urgencia é obrigatória") NivelUrgencia urgencia
) {
}
