package com.bank.account.api;

import com.bank.account.api.dto.*;
import com.bank.account.application.MovimientoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.util.*;

@RestController @RequestMapping("/movimientos")
public class MovimientoController {
    private final MovimientoService service;
    public MovimientoController(MovimientoService service){this.service=service;}
    @PostMapping public ResponseEntity<MovimientoResponse> crear(@Valid @RequestBody MovimientoRequest r){
        MovimientoResponse m=service.crear(r);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(m.movimientoId()).toUri()).body(m);
    }
    @GetMapping public List<MovimientoResponse> listar(){return service.listar();}
    @GetMapping("/{id}") public MovimientoResponse obtener(@PathVariable UUID id){return service.obtener(id);}
    @PutMapping("/{id}") public MovimientoResponse actualizar(@PathVariable UUID id,@Valid @RequestBody MovimientoUpdateRequest r){return service.actualizar(id,r);}
    @PatchMapping("/{id}") public MovimientoResponse actualizarParcial(@PathVariable UUID id,@Valid @RequestBody MovimientoPatchRequest r){return service.actualizarParcial(id,r);}
}
