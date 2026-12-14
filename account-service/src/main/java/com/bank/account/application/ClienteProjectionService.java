package com.bank.account.application;

import com.bank.account.infrastructure.messaging.ClienteEventMessage;
import com.bank.account.infrastructure.persistence.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
public class ClienteProjectionService {
    private final ClienteProjectionRepository clientes; private final EventoClienteProcesadoRepository procesados;
    public ClienteProjectionService(ClienteProjectionRepository clientes,EventoClienteProcesadoRepository procesados){this.clientes=clientes;this.procesados=procesados;}
    @Transactional
    public void aplicar(ClienteEventMessage event){
        if(event.eventId()==null || event.clienteId()==null || event.clienteId().isBlank() || event.version()<1)
            throw new ValidacionException("Evento de cliente incompleto");
        if(procesados.existsById(event.eventId())) return;
        var existing=clientes.findById(event.clienteId());
        if(existing.isEmpty()) clientes.save(new ClienteProjection(event.clienteId(),event.nombre(),event.identificacion(),event.estado(),event.version(),Instant.now()));
        else if(event.version()>existing.get().getVersion()) existing.get().aplicar(event.nombre(),event.identificacion(),event.estado(),event.version(),Instant.now());
        procesados.save(new EventoClienteProcesado(event.eventId(),Instant.now()));
    }
}
