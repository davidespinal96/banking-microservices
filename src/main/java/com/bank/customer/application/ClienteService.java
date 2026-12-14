package com.bank.customer.application;

import com.bank.customer.api.ClienteMapper;
import com.bank.customer.api.dto.*;
import com.bank.customer.domain.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ClienteService {
    private final ClienteRepository repository;
    private final ClienteMapper mapper;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher events;

    public ClienteService(ClienteRepository repository, ClienteMapper mapper, PasswordEncoder passwordEncoder, ApplicationEventPublisher events) {
        this.repository=repository; this.mapper=mapper; this.passwordEncoder=passwordEncoder; this.events=events;
    }
    @Transactional
    public ClienteResponse crear(ClienteRequest r) {
        validarIdentificacionNueva(r.identificacion());
        if (repository.existsByClienteId(r.clienteId())) throw new ConflictoException("El clienteId ya está registrado");
        Cliente c = new Cliente(r.clienteId(), passwordEncoder.encode(r.contrasena()), r.estado(), r.nombre(), r.genero(), r.edad(), r.identificacion(), r.direccion(), r.telefono());
        Cliente saved=repository.save(c); emitir(saved,"CLIENTE_CREADO"); return mapper.toResponse(saved);
    }
    @Transactional(readOnly=true) public List<ClienteResponse> listar() { return repository.findAll().stream().map(mapper::toResponse).toList(); }
    @Transactional(readOnly=true) public ClienteResponse obtener(UUID id) { return mapper.toResponse(buscar(id)); }
    @Transactional
    public ClienteResponse reemplazar(UUID id, ClienteUpdateRequest r) {
        Cliente c=buscar(id); validarIdentificacionActualizacion(r.identificacion(),id);
        if (!c.getClienteId().equals(r.clienteId())) throw new ConflictoException("clienteId es inmutable");
        boolean estabaActivo=c.isEstado();
        c.actualizarDatos(r.nombre(),r.genero(),r.edad(),r.identificacion(),r.direccion(),r.telefono()); c.actualizarEstado(r.estado());
        if (r.contrasena()!=null && !r.contrasena().isBlank()) c.actualizarHashContrasena(passwordEncoder.encode(r.contrasena()));
        emitirActualizacion(c,estabaActivo); return mapper.toResponse(c);
    }
    @Transactional
    public ClienteResponse actualizarParcial(UUID id, ClientePatchRequest r) {
        Cliente c=buscar(id);
        boolean estabaActivo=c.isEstado();
        String nombre=valor(r.nombre(),c.getNombre()), genero=valor(r.genero(),c.getGenero());
        Integer edad=valor(r.edad(),c.getEdad()); String identificacion=valor(r.identificacion(),c.getIdentificacion());
        String direccion=valor(r.direccion(),c.getDireccion()), telefono=valor(r.telefono(),c.getTelefono());
        validarIdentificacionActualizacion(identificacion,id);
        c.actualizarDatos(nombre,genero,edad,identificacion,direccion,telefono);
        if (r.estado()!=null) c.actualizarEstado(r.estado());
        if (r.contrasena()!=null) { if(r.contrasena().isBlank()) throw new ValidacionException("contrasena no puede estar vacía"); c.actualizarHashContrasena(passwordEncoder.encode(r.contrasena())); }
        emitirActualizacion(c,estabaActivo); return mapper.toResponse(c);
    }
    @Transactional public void eliminar(UUID id) {
        Cliente c=buscar(id);
        c.actualizarEstado(false);
        emitir(c,"CLIENTE_DESACTIVADO");
        repository.delete(c);
    }
    private Cliente buscar(UUID id) { return repository.findById(id).orElseThrow(()->new NoEncontradoException("Cliente no encontrado")); }
    private void validarIdentificacionNueva(String identification) { if(repository.existsByIdentificacion(identification)) throw new ConflictoException("La identificación ya está registrada"); }
    private void validarIdentificacionActualizacion(String identification, UUID id) { if(repository.existsByIdentificacionAndPersonaIdNot(identification,id)) throw new ConflictoException("La identificación ya está registrada"); }
    private void emitirActualizacion(Cliente c,boolean estabaActivo) { emitir(c,estabaActivo && !c.isEstado()?"CLIENTE_DESACTIVADO":"CLIENTE_ACTUALIZADO"); }
    private void emitir(Cliente c,String type) { events.publishEvent(new ClienteEvent(UUID.randomUUID(),type,c.getVersion()+1, Instant.now(),c.getClienteId(),c.getNombre(),c.getIdentificacion(),c.isEstado())); }
    private static <T> T valor(T actual,T anterior) { return actual==null?anterior:actual; }
}
