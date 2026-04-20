package com.async.controller;


import com.async.dto.TareaEstadoDTO;
import com.async.dto.TareaResponseDTO;
import com.async.model.TareaReporte;
import com.async.service.ReporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    @Autowired
    private ReporteService reporteService;

    // Endpoint para SOLICITAR un reporte (responde inmediatamente)
    @PostMapping
    public ResponseEntity<TareaResponseDTO> solicitarReporte() {
        String taskId = reporteService.solicitarReporte();
        TareaResponseDTO response = new TareaResponseDTO(
                taskId,
                "Reporte solicitado exitosamente. Use el ID para consultar el estado."
        );
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    // Endpoint para CONSULTAR el estado y resultado
    @GetMapping("/{taskId}")
    public ResponseEntity<TareaEstadoDTO> consultarEstado(@PathVariable String taskId) {
        TareaReporte tarea = reporteService.obtenerEstado(taskId);

        if (tarea == null) {
            return ResponseEntity.notFound().build();
        }

        TareaEstadoDTO response = new TareaEstadoDTO();
        response.setTaskId(tarea.getId());
        response.setEstado(tarea.getEstado());
        response.setResultado(tarea.getResultado());
        response.setMensajeError(tarea.getMensajeError());

        return ResponseEntity.ok(response);
    }
}