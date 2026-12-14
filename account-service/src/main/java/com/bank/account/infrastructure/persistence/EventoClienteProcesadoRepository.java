package com.bank.account.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface EventoClienteProcesadoRepository extends JpaRepository<EventoClienteProcesado,UUID> { }
