package com.async.service;


import com.async.config.RabbitMQConfig;
import com.async.model.TareaReporte;
import com.async.repository.TareaReporteRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class ReporteService {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private TareaReporteRepository tareaRepository;

    public String solicitarReporte() {
        // 1. Crear registro en BD con estado PENDIENTE
        TareaReporte tarea = new TareaReporte();
        tarea.setEstado("PENDIENTE");
        tarea.setFechaCreacion(LocalDateTime.now());
        TareaReporte tareaGuardada = tareaRepository.save(tarea);

        String taskId = tareaGuardada.getId();

        // 2. Enviar mensaje a RabbitMQ (el ID de la tarea)
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                taskId
        );

        System.out.println("📤 Mensaje enviado a cola para tarea: " + taskId);

        // 3. Devolver el ID de seguimiento
        return taskId;
    }

    public TareaReporte obtenerEstado(String taskId) {
        return tareaRepository.findById(taskId).orElse(null);
    }
}