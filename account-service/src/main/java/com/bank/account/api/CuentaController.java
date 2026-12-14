package com.bank.account.api;

import com.bank.account.api.dto.*;
import com.bank.account.application.CuentaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.util.*;

@RestController @RequestMapping("/cuentas")
public class CuentaController {
    private final CuentaService service;
    public CuentaController(CuentaService service){this.service=service;}
    @PostMapping public ResponseEntity<CuentaResponse> crear(@Valid @RequestBody CuentaRequest r){
        CuentaResponse c=service.crear(r);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(c.cuentaId()).toUri()).body(c);
    }
    @GetMapping public List<CuentaResponse> listar(){return service.listar();}
    @GetMapping("/{id}") public CuentaResponse obtener(@PathVariable UUID id){return service.obtener(id);}
    @PutMapping("/{id}") public CuentaResponse actualizar(@PathVariable UUID id,@Valid @RequestBody CuentaRequest r){return service.actualizar(id,r);}
}
