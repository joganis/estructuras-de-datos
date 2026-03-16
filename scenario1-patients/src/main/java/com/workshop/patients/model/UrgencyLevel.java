package com.workshop.patients.model;

/**
 * Nivel de urgencia médica — ordena pacientes en PriorityQueue.
 *
 * El valor ordinal (CRITICA=0 más alto, BAJA=3 más bajo) permite
 * usar Comparator natural en la PriorityQueue para que CRITICA
 * siempre salga primero.
 */
public enum UrgencyLevel {
    CRITICA(0, "Riesgo de muerte — atención inmediata"),
    ALTA(1,    "Dolor severo o condición urgente"),
    MEDIA(2,   "Condición moderada — puede esperar"),
    BAJA(3,    "Chequeo rutinario o síntomas leves");

    private final int priority;    // Menor = más urgente
    private final String description;

    UrgencyLevel(int priority, String description) {
        this.priority    = priority;
        this.description = description;
    }

    public int    getPriority()    { return priority; }
    public String getDescription() { return description; }
}
