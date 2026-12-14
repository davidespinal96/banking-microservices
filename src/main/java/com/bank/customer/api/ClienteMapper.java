package com.bank.customer.api;

import com.bank.customer.api.dto.ClienteResponse;
import com.bank.customer.domain.Cliente;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {
    public ClienteResponse toResponse(Cliente c) {
        return new ClienteResponse(c.getPersonaId(), c.getClienteId(), c.getNombre(), c.getGenero(), c.getEdad(),
                c.getIdentificacion(), c.getDireccion(), c.getTelefono(), c.isEstado());
    }
}
