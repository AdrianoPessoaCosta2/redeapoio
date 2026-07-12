package com.redeapoio.dto;

import jakarta.validation.constraints.NotNull;

public record AceitarSolicitacaoRequest(
        @NotNull(message = "ajudadorId é obrigatório") Long ajudadorId
) {
}
