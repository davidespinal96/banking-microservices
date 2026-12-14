package com.bank.customer.api;

import com.bank.customer.api.dto.*;
import com.bank.customer.application.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/clientes")
public class ClienteController {
    private final ClienteService service;
    public ClienteController(ClienteService service) { this.service=service; }
    @PostMapping public ResponseEntity<ClienteResponse> crear(@Valid @RequestBody ClienteRequest request) {
        ClienteResponse result=service.crear(request);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(result.personaId()).toUri()).body(result);
    }
    @GetMapping public List<ClienteResponse> listar() { return service.listar(); }
    @GetMapping("/{id}") public ClienteResponse obtener(@PathVariable UUID id) { return service.obtener(id); }
    @PutMapping("/{id}") public ClienteResponse reemplazar(@PathVariable UUID id,@Valid @RequestBody ClienteUpdateRequest request) { return service.reemplazar(id,request); }
    @PatchMapping("/{id}") public ClienteResponse actualizarParcial(@PathVariable UUID id,@Valid @RequestBody ClientePatchRequest request) { return service.actualizarParcial(id,request); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> eliminar(@PathVariable UUID id) { service.eliminar(id); return ResponseEntity.noContent().build(); }
}
