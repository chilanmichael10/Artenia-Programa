package com.artenia.api.dto;

import com.artenia.api.entity.Usuario;

public record UsuarioResponse(
    Integer idUsuario,
    Integer idRol,
    String nombres,
    String apellidos,
    String correo,
    String telefono,
    Boolean estado
) {
    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(
            u.getIdUsuario(), u.getRol().getIdRol(),
            u.getNombres(), u.getApellidos(),
            u.getCorreo(), u.getTelefono(), u.getEstado()
        );
    }
}