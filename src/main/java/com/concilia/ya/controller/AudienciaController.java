package com.concilia.ya.controller;

import com.concilia.ya.dto.AudienciaResultadoDTO;
import com.concilia.ya.dto.AudienciaCrearDTO;
import com.concilia.ya.dto.AudienciaDTO;
import com.concilia.ya.service.AudienciaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/audiencias")
@CrossOrigin(origins = "*")
public class AudienciaController {

    private final AudienciaService audienciaService;

    public AudienciaController(AudienciaService audienciaService) {
        this.audienciaService = audienciaService;
    }

    @PostMapping
    public ResponseEntity<AudienciaDTO> programar(@RequestBody AudienciaCrearDTO dto) {
        AudienciaDTO respuesta = audienciaService.programarAudiencia(dto);
        URI location = URI.create("/api/audiencias/" + respuesta.getId());
        return ResponseEntity.created(location).body(respuesta);
    }

    @GetMapping("/expediente/{idExpediente}")
    public ResponseEntity<List<AudienciaDTO>> listarPorExpediente(@PathVariable Integer idExpediente) {
        return ResponseEntity.ok(audienciaService.listarPorExpediente(idExpediente));
    }
    
    @PostMapping("/{idAudiencia}/resultado")
    public ResponseEntity<AudienciaDTO> registrarResultado(
            @PathVariable Integer idAudiencia,
            @RequestBody AudienciaResultadoDTO dto) {

        AudienciaDTO respuesta = audienciaService.registrarResultado(idAudiencia, dto);
        return ResponseEntity.ok(respuesta);
    }
}
