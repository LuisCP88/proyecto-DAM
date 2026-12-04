package com.softworld.mvp.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * Entidad Cliente del MVP «Cliente único multicanal».
 * RF-01: identificador único generado por el sistema.
 * NFR-01: rol asociado para control de accesos.
 */
@Entity
@Table(name = "clientes", uniqueConstraints = {
    @UniqueConstraint(columnNames = "nif"),
    @UniqueConstraint(columnNames = "id_unico")
})
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // RF-01: el ID único lo genera el SISTEMA en el alta (ver ClienteService),
    // por eso no puede ser @NotBlank en la entrada: el cliente nunca lo envía.
    @Column(name = "id_unico", nullable = false, unique = true, length = 20)
    @Size(max = 20, message = "El identificador único no puede superar los 20 caracteres")
    private String idUnico;

    @Column(name = "nif", nullable = false, unique = true, length = 15)
    @NotBlank(message = "El NIF es obligatorio")
    @Size(max = 15, message = "El NIF no puede superar los 15 caracteres")
    private String nif;

    @Column(name = "nombre", nullable = false, length = 100)
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String nombre;

    @Column(name = "apellidos", length = 100)
    @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres")
    private String apellidos;

    @Column(name = "email", length = 100)
    @Email(message = "El email no tiene un formato válido")
    @Size(max = 100, message = "El email no puede superar los 100 caracteres")
    private String email;

    @Column(name = "telefono", length = 20)
    @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
    private String telefono;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoCliente estado = EstadoCliente.ACTIVO;

    @Column(name = "fecha_alta", nullable = false)
    private LocalDateTime fechaAlta = LocalDateTime.now();

    @Column(name = "fecha_modificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "usuario_modificacion", length = 50)
    @Size(max = 50)
    private String usuarioModificacion;

    // Constructores
    public Cliente() {}

    public Cliente(String nif, String nombre, String apellidos, String email, String telefono) {
        this.nif = nif;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.telefono = telefono;
    }

    // Getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getIdUnico() { return idUnico; }
    public void setIdUnico(String idUnico) { this.idUnico = idUnico; }

    public String getNif() { return nif; }
    public void setNif(String nif) { this.nif = nif; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public EstadoCliente getEstado() { return estado; }
    public void setEstado(EstadoCliente estado) { this.estado = estado; }

    public LocalDateTime getFechaAlta() { return fechaAlta; }
    public void setFechaAlta(LocalDateTime fechaAlta) { this.fechaAlta = fechaAlta; }

    public LocalDateTime getFechaModificacion() { return fechaModificacion; }
    public void setFechaModificacion(LocalDateTime fechaModificacion) { this.fechaModificacion = fechaModificacion; }

    public String getUsuarioModificacion() { return usuarioModificacion; }
    public void setUsuarioModificacion(String usuarioModificacion) { this.usuarioModificacion = usuarioModificacion; }

    public enum EstadoCliente {
        ACTIVO, INACTIVO, BLOQUEADO
    }
}
