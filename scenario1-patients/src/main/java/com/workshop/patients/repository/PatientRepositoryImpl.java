package com.workshop.patients.repository;

import com.workshop.patients.model.Patient;
import com.workshop.patients.model.UrgencyLevel;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementación con múltiples colecciones coordinadas.
 *
 * ESTRUCTURAS USADAS Y POR QUÉ:
 *
 * 1. LinkedHashMap<String, Patient>  — almacén principal
 *    - Clave: documentNumber | Valor: Patient
 *    - O(1) inserción, búsqueda y eliminación
 *    - Mantiene orden de inserción (orden de llegada)
 *    - Reemplaza el combo ArrayList + HashMap
 *
 * 2. HashSet<String>  — control de duplicados
 *    - Redundante con LinkedHashMap.containsKey(), pero semánticamente
 *      expresa la intención: "conjunto de documentos registrados"
 *    - O(1) verificación — crítico antes de registrar
 *    - NOTA: en producción podría eliminarse y usar solo el mapa
 *
 * 3. PriorityQueue<Patient>  — cola de triage
 *    - Heap binario mínimo ordenado por UrgencyLevel.priority
 *    - O(log n) inserción y extracción del más urgente
 *    - IMPORTANTE: el mapa es la fuente de verdad.
 *      La PriorityQueue puede tener pacientes ya dados de alta
 *      (lazy deletion: se descartan al hacer poll()).
 *
 * Principio SRP: esta clase SOLO gestiona el almacenamiento.
 * Principio LSP: puede sustituir a PatientRepository en cualquier contexto.
 */
public class PatientRepositoryImpl implements PatientRepository {

    // Almacén principal: orden de llegada + búsqueda O(1)
    private final LinkedHashMap<String, Patient> patientsByDocument;

    // Control rápido de duplicados
    private final HashSet<String> registeredDocuments;

    // Cola de triage por urgencia
    private final PriorityQueue<Patient> triageQueue;

    public PatientRepositoryImpl() {
        this.patientsByDocument  = new LinkedHashMap<>();
        this.registeredDocuments = new HashSet<>();
        // Comparator natural de Patient (por urgency, luego arrivalTime)
        this.triageQueue         = new PriorityQueue<>();
    }

    /** Constructor con capacidad inicial para benchmarks grandes. */
    public PatientRepositoryImpl(int initialCapacity) {
        this.patientsByDocument  = new LinkedHashMap<>(initialCapacity, 0.75f);
        this.registeredDocuments = new HashSet<>(initialCapacity, 0.75f);
        this.triageQueue         = new PriorityQueue<>(Math.max(1, initialCapacity));
    }

    // ─── Escritura ────────────────────────────────────────────────────────────

    @Override
    public void register(Patient patient) {
        String doc = patient.getDocumentNumber();

        if (registeredDocuments.contains(doc)) {
            throw new IllegalStateException(
                "Paciente ya registrado con documento: " + doc);
        }

        patientsByDocument.put(doc, patient);
        registeredDocuments.add(doc);
        triageQueue.offer(patient);
    }

    @Override
    public boolean discharge(String documentNumber) {
        Patient removed = patientsByDocument.remove(documentNumber);
        if (removed == null) return false;

        registeredDocuments.remove(documentNumber);
        removed.markAttended();
        // No se elimina de triageQueue aquí (lazy deletion):
        // al hacer poll() se descarta si ya no está en el mapa.
        return true;
    }

    // ─── Lectura ──────────────────────────────────────────────────────────────

    @Override
    public Optional<Patient> findByDocument(String documentNumber) {
        return Optional.ofNullable(patientsByDocument.get(documentNumber));
    }

    @Override
    public boolean existsByDocument(String documentNumber) {
        return registeredDocuments.contains(documentNumber);
    }

    /**
     * Extrae el paciente más urgente.
     * Lazy deletion: descarta pacientes que ya fueron dados de alta.
     */
    @Override
    public Optional<Patient> attendMostUrgent() {
        while (!triageQueue.isEmpty()) {
            Patient candidate = triageQueue.poll();
            // Verificar si sigue registrado (no fue dado de alta)
            if (registeredDocuments.contains(candidate.getDocumentNumber())) {
                discharge(candidate.getDocumentNumber());
                return Optional.of(candidate);
            }
            // Si ya no está, fue dado de alta directamente — continuar
        }
        return Optional.empty();
    }

    @Override
    public Collection<Patient> findAllByArrivalOrder() {
        // LinkedHashMap ya mantiene orden de inserción
        return Collections.unmodifiableCollection(patientsByDocument.values());
    }

    @Override
    public Collection<Patient> findByUrgencyLevel(UrgencyLevel level) {
        return patientsByDocument.values().stream()
            .filter(p -> p.getUrgencyLevel() == level)
            .collect(Collectors.toList());
    }

    @Override
    public int count() {
        return patientsByDocument.size();
    }

    @Override
    public void clear() {
        patientsByDocument.clear();
        registeredDocuments.clear();
        triageQueue.clear();
    }
}
