package com.workshop.patients.service;

import com.workshop.patients.model.Patient;
import com.workshop.patients.model.UrgencyLevel;
import com.workshop.patients.repository.PatientRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementación del servicio de pacientes.
 *
 * Principio SRP: maneja lógica de negocio (validaciones, generación de ID).
 * Principio DIP: depende de PatientRepository (interfaz), no de
 *               PatientRepositoryImpl (implementación concreta).
 *
 * La inyección del repositorio en el constructor permite:
 * - Tests: inyectar un mock del repositorio
 * - Producción: inyectar la implementación real
 */
public class PatientServiceImpl implements PatientService {

    // Dependencia hacia la ABSTRACCIÓN, no la implementación concreta
    private final PatientRepository repository;

    public PatientServiceImpl(PatientRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository requerido");
    }

    @Override
    public Patient registerPatient(String documentNumber, String fullName,
                                   UrgencyLevel urgencyLevel) {
        // Validaciones de negocio (SRP: el repositorio no valida)
        if (documentNumber == null || documentNumber.isBlank()) {
            throw new IllegalArgumentException("Número de documento no puede estar vacío");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Nombre del paciente no puede estar vacío");
        }
        if (urgencyLevel == null) {
            throw new IllegalArgumentException("Nivel de urgencia requerido");
        }

        // Generación del ID: responsabilidad del servicio, no del modelo
        String id = UUID.randomUUID().toString();

        Patient patient = new Patient(
            id,
            documentNumber.trim(),
            fullName.trim(),
            LocalDateTime.now(),
            urgencyLevel
        );

        repository.register(patient); // Delega almacenamiento al repositorio
        return patient;
    }

    @Override
    public Optional<Patient> findPatient(String documentNumber) {
        return repository.findByDocument(documentNumber);
    }

    @Override
    public boolean isRegistered(String documentNumber) {
        return repository.existsByDocument(documentNumber);
    }

    @Override
    public Optional<Patient> attendNextUrgent() {
        return repository.attendMostUrgent();
    }

    @Override
    public Collection<Patient> listByArrival() {
        return repository.findAllByArrivalOrder();
    }

    @Override
    public Collection<Patient> listByUrgency(UrgencyLevel level) {
        return repository.findByUrgencyLevel(level);
    }

    @Override
    public boolean discharge(String documentNumber) {
        return repository.discharge(documentNumber);
    }

    @Override
    public int totalRegistered() {
        return repository.count();
    }
}
