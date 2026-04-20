package com.async.service;


import com.async.model.TareaReporte;
import com.async.repository.TareaReporteRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Random;

@Service
public class ReporteProcessorService {

    @Autowired
    private TareaReporteRepository tareaRepository;

    // Este método escucha la cola de RabbitMQ y procesa en segundo plano
    @RabbitListener(queues = "reporte_queue")
    public void procesarReporte(String taskId) {
        try {
            System.out.println("📥 Procesando tarea: " + taskId);

            // Buscar la tarea en BD
            TareaReporte tarea = tareaRepository.findById(taskId)
                    .orElseThrow(() -> new RuntimeException("Tarea no encontrada"));

            // Cambiar estado a PROCESANDO
            tarea.setEstado("PROCESANDO");
            tareaRepository.save(tarea);

            // SIMULAR PROCESO PESADO (esto es lo que tarda)
            System.out.println("⏳ Generando reporte pesado para tarea: " + taskId);
            Thread.sleep(8000); // Simula 8 segundos de procesamiento

            // Simular generación de reporte
            Random random = new Random();
            int numeroReporte = random.nextInt(1000);
            String resultado = "Reporte_" + numeroReporte + "_generado_" + LocalDateTime.now();

            // Actualizar tarea como COMPLETADA
            tarea.setEstado("COMPLETADO");
            tarea.setResultado(resultado);
            tarea.setFechaCompletado(LocalDateTime.now());
            tareaRepository.save(tarea);

            System.out.println("✅ Tarea completada: " + taskId + " - Resultado: " + resultado);

        } catch (Exception e) {
            System.err.println("❌ Error procesando tarea: " + taskId);
            e.printStackTrace();

            // Actualizar tarea con error
            TareaReporte tarea = tareaRepository.findById(taskId).orElse(null);
            if (tarea != null) {
                tarea.setEstado("ERROR");
                tarea.setMensajeError(e.getMessage());
                tareaRepository.save(tarea);
            }
        }
    }
}