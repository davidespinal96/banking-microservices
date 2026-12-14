package com.bank.account.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.Instant;

public interface MovimientoRepository extends JpaRepository<Movimiento, UUID> {
    List<Movimiento> findAllByOrderByFechaAscMovimientoIdAsc();
    List<Movimiento> findByCuentaCuentaIdOrderByFechaAscMovimientoIdAsc(UUID cuentaId);
    List<Movimiento> findByCuentaCuentaIdAndFechaGreaterThanEqualAndFechaLessThanOrderByFechaAscMovimientoIdAsc(UUID cuentaId,Instant inicio,Instant finExclusivo);
    Optional<Movimiento> findFirstByCuentaCuentaIdAndFechaLessThanOrderByFechaDescMovimientoIdDesc(UUID cuentaId,Instant finExclusivo);
}
