package com.artenia.api.dto;

public record LoginResponse(
    String token,
    String tipo,
    UsuarioResponse usuario
) {}