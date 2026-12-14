package com.bank.customer.domain;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(properties={"spring.datasource.url=jdbc:h2:mem:customers;MODE=PostgreSQL;DB_CLOSE_DELAY=-1","spring.datasource.driver-class-name=org.h2.Driver","spring.datasource.username=sa","spring.datasource.password=","spring.jpa.hibernate.ddl-auto=create-drop","spring.flyway.enabled=false"})
class ClientePersistenceTest {
    @Autowired ClienteRepository repository;
    @Test void persisteClienteConPkHeredadaDePersona() {
        Cliente saved=repository.saveAndFlush(new Cliente("CLI-7","$2a$hash",true,"Luis","Masculino",25,"ID-7","Quito","099"));
        assertNotNull(saved.getPersonaId());
        assertEquals(saved.getPersonaId(),repository.findByClienteId("CLI-7").orElseThrow().getPersonaId());
    }
}
