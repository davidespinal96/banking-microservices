package com.bank.customer.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClienteDomainTest {
    @Test void clienteConservaLosDatosHeredadosYAplicaActualizacionesDeDominio(){
        Cliente cliente=new Cliente("CLI-DOMAIN","$2a$hash",true,"Lucía Pérez","Femenino",29,"ID-29","Calle 1","0991112233");
        assertEquals("CLI-DOMAIN",cliente.getClienteId());
        assertEquals("Lucía Pérez",cliente.getNombre());
        assertEquals("ID-29",cliente.getIdentificacion());
        assertTrue(cliente.isEstado());

        cliente.actualizarDatos("Lucía P.","Femenino",30,"ID-30","Calle 2","0994445566");
        cliente.actualizarEstado(false);

        assertEquals("Lucía P.",cliente.getNombre());
        assertEquals(30,cliente.getEdad());
        assertEquals("ID-30",cliente.getIdentificacion());
        assertEquals("Calle 2",cliente.getDireccion());
        assertFalse(cliente.isEstado());
    }
}
