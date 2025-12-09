package com.concilia.ya.controller;

import com.concilia.ya.dto.RevisionSolicitudDTO;
import com.concilia.ya.dto.SolicitudConciliacionCrearDTO;
import com.concilia.ya.dto.SolicitudConciliacionRespuestaDTO;
import com.concilia.ya.service.SolicitudConciliacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/solicitudes")
@CrossOrigin(origins = "*")
public class SolicitudConciliacionController {

    private final SolicitudConciliacionService solicitudService;

    public SolicitudConciliacionController(SolicitudConciliacionService solicitudService) {
        this.solicitudService = solicitudService;
    }

    @PostMapping
    public ResponseEntity<SolicitudConciliacionRespuestaDTO> crear(
            @RequestBody SolicitudConciliacionCrearDTO dto) {

        SolicitudConciliacionRespuestaDTO respuesta = solicitudService.crearSolicitud(dto);
        URI location = URI.create("/api/solicitudes/" + respuesta.getIdSolicitud());
        return ResponseEntity.created(location).body(respuesta);
    }
    
    @PostMapping("/{idSolicitud}/revision")
    public ResponseEntity<SolicitudConciliacionRespuestaDTO> revisar(
            @PathVariable Integer idSolicitud,
            @RequestBody RevisionSolicitudDTO dto) {

        SolicitudConciliacionRespuestaDTO respuesta = solicitudService.revisarSolicitud(idSolicitud, dto);
        return ResponseEntity.ok(respuesta);
    }
}
