package com.redesblockchain.modules.content.application;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Markdown que se quiere previsualizar antes de guardarlo. */
public record VistaPreviaRequest(@NotNull @Size(max = 200_000, message = "{limite.caracteres}") String markdown) {
}
