package com.concilia.ya.controller;

import com.concilia.ya.dto.DecisionDesignacionDTO;
import com.concilia.ya.dto.DesignacionConciliadorDTO;
import com.concilia.ya.service.DesignacionConciliadorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api")
public class DesignacionConciliadorController {

    private final DesignacionConciliadorService designacionService;

    public DesignacionConciliadorController(DesignacionConciliadorService designacionService) {
        this.designacionService = designacionService;
    }

    // RF03.1: el conciliador ve sus designaciones (puedes filtrar por estado=PENDIENTE)
    @GetMapping("/conciliadores/{idConciliador}/designaciones")
    public ResponseEntity<List<DesignacionConciliadorDTO>> listarDesignaciones(
            @PathVariable Integer idConciliador,
            @RequestParam(required = false) String estado) {

        List<DesignacionConciliadorDTO> lista =
                designacionService.listarDesignacionesDeConciliador(idConciliador, estado);
        return ResponseEntity.ok(lista);
    }

    // RF03.2: Aceptar o rechazar
    @PostMapping("/designaciones/{idDesignacion}/respuesta")
    public ResponseEntity<DesignacionConciliadorDTO> responderDesignacion(
            @PathVariable Integer idDesignacion,
            @RequestBody DecisionDesignacionDTO dto) {

        DesignacionConciliadorDTO respuesta =
                designacionService.responderDesignacion(idDesignacion, dto);
        return ResponseEntity.ok(respuesta);
    }
}
