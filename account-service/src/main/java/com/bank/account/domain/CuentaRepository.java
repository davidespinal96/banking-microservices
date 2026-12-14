package com.bank.account.domain;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface CuentaRepository extends JpaRepository<Cuenta, UUID> {
    boolean existsByNumeroCuenta(String numeroCuenta);
    boolean existsByNumeroCuentaAndCuentaIdNot(String numeroCuenta, UUID cuentaId);
    java.util.List<Cuenta> findAllByClienteIdOrderByNumeroCuentaAsc(String clienteId);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select c from Cuenta c where c.cuentaId = :id")
    Optional<Cuenta> buscarParaActualizar(@Param("id") UUID id);
}
