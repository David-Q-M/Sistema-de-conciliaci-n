package com.concilia.ya.controller;

import com.concilia.ya.service.InvitacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/audiencias")
@CrossOrigin(origins = "*")
public class InvitacionController {

    private final InvitacionService invitacionService;

    public InvitacionController(InvitacionService invitacionService) {
        this.invitacionService = invitacionService;
    }

    /**
     * Genera invitaciones (documentos + notificaciones) para la audiencia indicada.
     * idUsuarioResponsable normalmente será el conciliador o notificador.
     */
    @PostMapping("/{idAudiencia}/invitaciones")
    public ResponseEntity<String> generarInvitaciones(
            @PathVariable Integer idAudiencia,
            @RequestParam Integer idUsuarioResponsable) {

        int cantidad = invitacionService.generarInvitacionesParaAudiencia(idAudiencia, idUsuarioResponsable);
        return ResponseEntity.ok("Invitaciones generadas: " + cantidad);
    }
}
