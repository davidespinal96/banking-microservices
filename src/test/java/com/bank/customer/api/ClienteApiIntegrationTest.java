package com.bank.customer.api;

import com.bank.customer.domain.ClienteRepository;
import com.bank.customer.domain.OutboxEventRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties={"spring.datasource.url=jdbc:h2:mem:customer-api;MODE=PostgreSQL;DB_CLOSE_DELAY=-1","spring.datasource.driver-class-name=org.h2.Driver","spring.datasource.username=sa","spring.datasource.password=","spring.jpa.hibernate.ddl-auto=create-drop","spring.flyway.enabled=false","spring.rabbitmq.listener.simple.auto-startup=false","outbox.publish-delay-ms=3600000"})
class ClienteApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ClienteRepository clientes;
    @Autowired OutboxEventRepository outbox;

    @BeforeEach void limpiar(){outbox.deleteAll();clientes.deleteAll();}

    @Test void altaPersisteClientePublicableYPermiteConsultaIndividualYListado() throws Exception {
        String request="""
                {"clienteId":"CLI-API-1","contrasena":"secret123","estado":true,"nombre":"Ana Ruiz","genero":"Femenino","edad":31,"identificacion":"ID-API-1","direccion":"Calle 8","telefono":"0991234567"}
                """;
        var created=mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.clienteId").value("CLI-API-1"))
                .andExpect(jsonPath("$.contrasena").doesNotExist()).andReturn();
        String personaId=JsonPath.read(created.getResponse().getContentAsString(),"$.personaId");
        mvc.perform(get("/clientes/{id}",personaId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana Ruiz")).andExpect(jsonPath("$.contrasena").doesNotExist());
        mvc.perform(get("/clientes")).andExpect(status().isOk()).andExpect(jsonPath("$[0].clienteId").value("CLI-API-1"));
        org.junit.jupiter.api.Assertions.assertEquals(1,outbox.count());
    }

    @Test void duplicadoDeIdentificacionDevuelve409() throws Exception {
        String request="""
                {"clienteId":"CLI-API-2","contrasena":"secret123","estado":true,"nombre":"Ana Ruiz","genero":"Femenino","edad":31,"identificacion":"ID-DUP","direccion":"Calle 8","telefono":"0991234567"}
                """;
        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(request)).andExpect(status().isCreated());
        String duplicate=request.replace("CLI-API-2","CLI-API-3");
        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(duplicate))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.message").value("La identificación ya está registrada"));
    }

    @Test void eliminarPublicaEventoDeDesactivacionAntesDeEliminarCliente() throws Exception {
        String request="""
                {"clienteId":"CLI-API-DELETE","contrasena":"secret123","estado":true,"nombre":"Eva Ruiz","genero":"Femenino","edad":31,"identificacion":"ID-API-DELETE","direccion":"Calle 8","telefono":"0991234567"}
                """;
        var created=mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated()).andReturn();
        String personaId=JsonPath.read(created.getResponse().getContentAsString(),"$.personaId");

        mvc.perform(delete("/clientes/{id}",personaId)).andExpect(status().isNoContent());

        org.junit.jupiter.api.Assertions.assertFalse(clientes.existsById(java.util.UUID.fromString(personaId)));
        org.junit.jupiter.api.Assertions.assertTrue(outbox.findAll().stream()
                .anyMatch(event->event.getRoutingKey().equals("cliente.desactivado")
                        && event.getPayload().contains("\"estado\":false")));
    }

    @Test void patchSoloActualizaCamposEnviadosYRechazaCamposEnBlanco() throws Exception {
        String request="""
                {"clienteId":"CLI-API-PATCH","contrasena":"secret123","estado":true,"nombre":"Nombre original","genero":"Femenino","edad":31,"identificacion":"ID-API-PATCH","direccion":"Calle 8","telefono":"0991234567"}
                """;
        var created=mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated()).andReturn();
        String personaId=JsonPath.read(created.getResponse().getContentAsString(),"$.personaId");

        mvc.perform(patch("/clientes/{id}",personaId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Nombre parcial\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Nombre parcial"))
                .andExpect(jsonPath("$.direccion").value("Calle 8"));
        mvc.perform(patch("/clientes/{id}",personaId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"   \"}"))
                .andExpect(status().isBadRequest());
    }
}
