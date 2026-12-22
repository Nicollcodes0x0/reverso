package cl.reverso.dto.auth;

import cl.reverso.entity.Rol;

public record UsuarioDto(Long id, String nombre, String email, Rol rol) {
}
