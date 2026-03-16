package com.workshop.patients.repository;

import com.workshop.patients.model.Patient;
import com.workshop.patients.model.UrgencyLevel;

import java.util.Collection;
import java.util.Optional;

/**
 * Contrato del repositorio de pacientes.
 *
 * Principio ISP: la interfaz expone solo lo que los clientes necesitan.
 * Principio DIP: PatientService depende de esta abstracción, no de
 *               la implementación concreta LinkedHashMap.
 *
 * Principio OCP: para cambiar la colección subyacente (ej: base de datos)
 * solo se crea una nueva implementación — sin tocar el servicio.
 */
public interface PatientRepository {

    /**
     * Registra un paciente. Lanza excepción si el documento ya existe.
     * Complejidad esperada: O(1) amortizado.
     */
    void register(Patient patient);

    /**
     * Busca por número de documento.
     * Complejidad esperada: O(1) promedio.
     */
    Optional<Patient> findByDocument(String documentNumber);

    /**
     * Retorna true si el documento ya está registrado.
     * Complejidad esperada: O(1) promedio.
     */
    boolean existsByDocument(String documentNumber);

    /**
     * Extrae el paciente más urgente de la cola de triage.
     * Complejidad esperada: O(log n).
     */
    Optional<Patient> attendMostUrgent();

    /**
     * Todos los pacientes en orden de llegada (sin importar urgencia).
     * Complejidad esperada: O(n).
     */
    Collection<Patient> findAllByArrivalOrder();

    /**
     * Pacientes por nivel de urgencia específico.
     */
    Collection<Patient> findByUrgencyLevel(UrgencyLevel level);

    /**
     * Elimina paciente del registro (alta médica).
     * Complejidad esperada: O(1) promedio.
     */
    boolean discharge(String documentNumber);

    /** Número total de pacientes registrados. */
    int count();

    /** Limpia todos los datos (útil para benchmarking). */
    void clear();
}
