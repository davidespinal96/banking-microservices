package com.bank.account.application;

import com.bank.account.infrastructure.messaging.ClienteEventMessage;
import com.bank.account.infrastructure.persistence.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import java.time.Instant;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(ClienteProjectionService.class)
@TestPropertySource(properties={"spring.datasource.url=jdbc:h2:mem:client-projection;MODE=PostgreSQL;DB_CLOSE_DELAY=-1","spring.datasource.driver-class-name=org.h2.Driver","spring.datasource.username=sa","spring.datasource.password=","spring.jpa.hibernate.ddl-auto=create-drop","spring.flyway.enabled=false"})
class ClienteProjectionServiceTest {
    @Autowired ClienteProjectionService service;
    @Autowired ClienteProjectionRepository projections;
    @Autowired EventoClienteProcesadoRepository processed;

    @Test void aplicaVersionMasRecienteYEsIdempotente(){
        var first=new ClienteEventMessage(UUID.randomUUID(),"CLIENTE_CREADO",1,Instant.now(),"CLI-9","Marta","ID-9",true);
        var newer=new ClienteEventMessage(UUID.randomUUID(),"CLIENTE_DESACTIVADO",2,Instant.now(),"CLI-9","Marta G.","ID-9",false);
        service.aplicar(first); service.aplicar(newer); service.aplicar(first); service.aplicar(newer);
        var projection=projections.findById("CLI-9").orElseThrow();
        assertEquals(2,projection.getVersion()); assertEquals("Marta G.",projection.getNombre()); assertFalse(projection.isEstado());
        assertEquals(2,processed.count());
    }
}
