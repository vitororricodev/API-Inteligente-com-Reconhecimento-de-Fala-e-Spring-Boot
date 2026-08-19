package com.projeto.financeiro.dto.request;

import com.projeto.financeiro.entity.enums.TipoTransacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @NotBlank @Size(max = 100) String nome,
        @NotNull TipoTransacao tipo) {
}
