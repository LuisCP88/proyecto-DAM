package com.softworld.mvp.service;

import com.softworld.mvp.model.Cliente;
import com.softworld.mvp.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Servicio de clientes.
 * RF-01: genera identificador único al dar de alta.
 * RF-04: detecta duplicados por NIF/nombre y devuelve aviso sin crear.
 * NFR-01: registra usuario de modificación para auditoría básica.
 */
@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    /**
     * Intenta dar de alta un cliente.
     *
     * @return Resultado con el cliente creado, o con aviso de duplicado si ya existe un NIF igual.
     */
    @Transactional
public AltaResultado altaCliente(Cliente cliente, String usuario) {
        Optional<Cliente> existentePorNif = clienteRepository.findByNif(cliente.getNif());

        if (existentePorNif.isPresent()) {
            // RF-04: aviso de duplicado, exige confirmación explícita del usuario
            return new AltaResultado(false, existentePorNif.get(),
                    "Ya existe un cliente con este NIF. Confirme explícitamente si desea crear una ficha duplicada.");
        }

        // Generar identificador único (RF-01)
        String idUnico = generarIdUnico();
        cliente.setIdUnico(idUnico);
        cliente.setEstado(Cliente.EstadoCliente.ACTIVO);

        // NFR-01: auditoría básica
        cliente.setUsuarioModificacion(usuario);
        cliente.setFechaModificacion(java.time.LocalDateTime.now());

        Cliente guardado = clienteRepository.save(cliente);
        return new AltaResultado(true, guardado, "Cliente dado de alta correctamente");
    }

    public Optional<Cliente> buscarPorId(Long id) {
        return clienteRepository.findById(id);
    }

    public Optional<Cliente> buscarPorIdUnico(String idUnico) {
        return clienteRepository.findByIdUnico(idUnico);
    }

    public List<Cliente> buscarTodos() {
        return clienteRepository.findAll();
    }

    private String generarIdUnico() {
        // Formato: CLI-YYYYMMDD-XXXX (secuencial simple para el slice)
        String fecha = java.time.LocalDate.now().toString().replace("-", "");
        long contador = clienteRepository.count() + 1;
        return String.format("CLI-%s-%04d", fecha, contador);
    }

    /**
     * Resultado del alta: indica si se creó o si hay un duplicado pendiente de confirmación.
     */
    public record AltaResultado(boolean creado, Cliente cliente, String mensaje) {}
}
