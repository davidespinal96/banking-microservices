package com.bank.customer.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ClienteRepository extends JpaRepository<Cliente, UUID> {
    boolean existsByIdentificacion(String identificacion);
    boolean existsByIdentificacionAndPersonaIdNot(String identificacion, UUID personaId);
    boolean existsByClienteId(String clienteId);
    Optional<Cliente> findByClienteId(String clienteId);
}
