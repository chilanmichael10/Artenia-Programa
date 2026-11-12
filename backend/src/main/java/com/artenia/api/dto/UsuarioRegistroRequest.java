package com.artenia.api.dto;

import jakarta.validation.constraints.*;

public record UsuarioRegistroRequest(
    @NotNull Integer idRol,
    @NotBlank @Size(max=80) String nombres,
    @NotBlank @Size(max=80) String apellidos,
    @NotBlank @Email @Size(max=120) String correo,
    @NotBlank @Size(min=8,max=72) String password,
    @Size(max=20) String telefono
) {}