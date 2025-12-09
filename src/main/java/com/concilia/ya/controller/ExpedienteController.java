package com.concilia.ya.controller;

import com.concilia.ya.dto.ExpedienteDetalleDTO;
import com.concilia.ya.dto.ExpedienteResumenDTO;
import com.concilia.ya.service.ExpedienteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/expedientes")
@CrossOrigin(origins = "*")
public class ExpedienteController {

    private final ExpedienteService expedienteService;

    public ExpedienteController(ExpedienteService expedienteService) {
        this.expedienteService = expedienteService;
    }

    // Lista general (para admin/director)
    @GetMapping
    public ResponseEntity<List<ExpedienteResumenDTO>> listarTodos() {
        return ResponseEntity.ok(expedienteService.listarTodos());
    }

    // Detalle de un expediente
    @GetMapping("/{id}")
    public ResponseEntity<ExpedienteDetalleDTO> obtenerDetalle(@PathVariable Integer id) {
        return ResponseEntity.ok(expedienteService.obtenerDetalle(id));
    }

    // Lista de expedientes donde el usuario es SOLICITANTE
    @GetMapping("/solicitante/{idUsuario}")
    public ResponseEntity<List<ExpedienteResumenDTO>> listarPorSolicitante(@PathVariable Integer idUsuario) {
        return ResponseEntity.ok(expedienteService.listarPorSolicitante(idUsuario));
    }

    // Lista de expedientes donde el usuario es CONCILIADOR ACTUAL
    @GetMapping("/conciliador/{idUsuario}")
    public ResponseEntity<List<ExpedienteResumenDTO>> listarPorConciliador(@PathVariable Integer idUsuario) {
        return ResponseEntity.ok(expedienteService.listarPorConciliador(idUsuario));
    }
}
