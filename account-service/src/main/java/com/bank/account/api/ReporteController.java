package com.bank.account.api;

import com.bank.account.api.dto.EstadoCuentaResponse;
import com.bank.account.application.ReporteService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController @RequestMapping("/reportes") @Validated
public class ReporteController {
    private final ReporteService service;
    public ReporteController(ReporteService service){this.service=service;}
    @GetMapping public EstadoCuentaResponse estadoCuenta(@RequestParam @NotBlank String clienteId,
            @RequestParam @NotNull @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam @NotNull @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fechaHasta){
        return service.estadoCuenta(clienteId,fechaDesde,fechaHasta);
    }
}
