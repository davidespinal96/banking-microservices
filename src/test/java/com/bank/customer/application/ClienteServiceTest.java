package com.bank.customer.application;

import com.bank.customer.api.ClienteMapper;
import com.bank.customer.api.dto.ClienteRequest;
import com.bank.customer.domain.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClienteServiceTest {
    @Test void crearGuardaContrasenaBCryptYEmiteEvento() {
        ClienteRepository repo=mock(ClienteRepository.class);
        when(repo.existsByIdentificacion("010203")).thenReturn(false);
        when(repo.existsByClienteId("CLI-1")).thenReturn(false);
        when(repo.save(any())).thenAnswer(i->i.getArgument(0));
        ApplicationEventPublisher publisher=mock(ApplicationEventPublisher.class);
        ClienteService service=new ClienteService(repo,new ClienteMapper(),new BCryptPasswordEncoder(),publisher);
        var result=service.crear(new ClienteRequest("CLI-1","secreto",true,"Ana Pérez","Femenino",30,"010203","Centro","0991234567"));
        assertEquals("CLI-1",result.clienteId());
        assertFalse(result.toString().contains("secreto"));
        verify(repo).save(argThat(c -> c.getPersonaId()==null && c.getClienteId().equals("CLI-1") && c.isEstado()));
        verify(publisher).publishEvent(any(ClienteEvent.class));
    }
}
