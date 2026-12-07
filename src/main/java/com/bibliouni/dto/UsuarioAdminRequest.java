package com.bibliouni.dto;

import com.bibliouni.model.NombreRol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 * Alta de usuarios por parte de un ADMIN, indicando sus roles.
 *
 * @author Grisel Merino Garcia – Validaciones, errores y documentación
 */
public record UsuarioAdminRequest(
        @Schema(example = "Carlos Medina")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
        String nombre,

        @Schema(example = "carlos.medina@bibliouni.edu.pe")
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        String email,

        @Schema(example = "Carlos2026*")
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, max = 60, message = "La contraseña debe tener entre 8 y 60 caracteres")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$",
                message = "La contraseña debe contener al menos una letra y un número")
        String password,

        @Schema(example = "D20260001")
        @Pattern(regexp = "^[A-Z]\\d{6,11}$",
                message = "El código universitario debe empezar con una letra mayúscula seguida de 6 a 11 dígitos")
        String codigoUniversitario,

        @Schema(example = "[\"ADMIN\"]")
        @NotEmpty(message = "Debe indicar al menos un rol")
        Set<NombreRol> roles) {
}
