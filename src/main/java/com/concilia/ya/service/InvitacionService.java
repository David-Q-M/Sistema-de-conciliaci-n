package com.concilia.ya.service;

public interface InvitacionService {

    /**
     * Genera documentos de invitación (Formato C) y notificaciones
     * para solicitante e invitado de la audiencia indicada.
     *
     * @param idAudiencia           audiencia a notificar
     * @param idUsuarioResponsable  usuario que ejecuta la acción (conciliador o notificador)
     * @return cantidad de notificaciones generadas
     */
    int generarInvitacionesParaAudiencia(Integer idAudiencia, Integer idUsuarioResponsable);
}
