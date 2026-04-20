package com.async.dto;

public class TareaResponseDTO {
    private String taskId;
    private String mensaje;

    public TareaResponseDTO(String taskId, String mensaje) {
        this.taskId = taskId;
        this.mensaje = mensaje;
    }

    // Getters y Setters
    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}