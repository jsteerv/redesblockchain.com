package com.redesblockchain.modules.users.api;

/** Token CSRF de la sesion: la SPA lo envia despues en la cabecera indicada. */
public record CsrfDto(String headerName, String parameterName, String token) {
}
