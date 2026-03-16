package com.workshop.patients.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidad Paciente — modelo de dominio inmutable.
 *
 * Principio SRP: esta clase solo representa los datos de un paciente.
 * La lógica de negocio vive en PatientServiceImpl.
 *
 * Implements Comparable para que PriorityQueue pueda ordenar por urgencia.
 * Si dos pacientes tienen misma urgencia, gana quien llegó primero (FIFO).
 */
public class Patient implements Comparable<Patient> {

    private final String         id;            // UUID interno
    private final String         documentNumber; // Clave de búsqueda
    private final String         fullName;
    private final LocalDateTime  arrivalTime;
    private final UrgencyLevel   urgencyLevel;
    private       boolean        attended;

    public Patient(String id, String documentNumber, String fullName,
                   LocalDateTime arrivalTime, UrgencyLevel urgencyLevel) {
        this.id             = Objects.requireNonNull(id, "id requerido");
        this.documentNumber = Objects.requireNonNull(documentNumber, "documento requerido");
        this.fullName       = Objects.requireNonNull(fullName, "nombre requerido");
        this.arrivalTime    = Objects.requireNonNull(arrivalTime, "hora de llegada requerida");
        this.urgencyLevel   = Objects.requireNonNull(urgencyLevel, "urgencia requerida");
        this.attended       = false;
    }

    // ─── Comparable para PriorityQueue ───────────────────────────────────────

    @Override
    public int compareTo(Patient other) {
        // Primero: urgencia (CRITICA=0 sale antes que BAJA=3)
        int urgencyCompare = Integer.compare(
            this.urgencyLevel.getPriority(),
            other.urgencyLevel.getPriority()
        );
        if (urgencyCompare != 0) return urgencyCompare;

        // Segundo: orden de llegada (FIFO dentro del mismo nivel)
        return this.arrivalTime.compareTo(other.arrivalTime);
    }

    // ─── Equals / HashCode basados en documentNumber (clave de negocio) ─────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Patient)) return false;
        Patient p = (Patient) o;
        return documentNumber.equals(p.documentNumber);
    }

    @Override
    public int hashCode() {
        return documentNumber.hashCode();
    }

    // ─── Getters ──────────────────────────────────────────────────────────────

    public String         getId()             { return id; }
    public String         getDocumentNumber() { return documentNumber; }
    public String         getFullName()       { return fullName; }
    public LocalDateTime  getArrivalTime()    { return arrivalTime; }
    public UrgencyLevel   getUrgencyLevel()   { return urgencyLevel; }
    public boolean        isAttended()        { return attended; }
    public void           markAttended()      { this.attended = true; }

    @Override
    public String toString() {
        return String.format("Patient{doc='%s', name='%s', urgency=%s, arrived=%s}",
            documentNumber, fullName, urgencyLevel, arrivalTime.toLocalTime());
    }
}
