package com.workshop.patients.service;

import com.workshop.patients.model.Patient;
import com.workshop.patients.model.UrgencyLevel;

import java.util.Collection;
import java.util.Optional;

/**
 * Contrato de la capa de servicio para pacientes.
 *
 * Principio DIP: los controladores/Main dependen de esta interfaz,
 * no de PatientServiceImpl.
 *
 * Esta capa es responsable de la lógica de negocio (validaciones,
 * creación del Patient con UUID, etc.). El repositorio solo almacena.
 */
public interface PatientService {

    /**
     * Registra un nuevo paciente.
     * Genera el ID automáticamente.
     *
     * @throws IllegalArgumentException si el documento está vacío
     * @throws IllegalStateException    si el documento ya existe
     */
    Patient registerPatient(String documentNumber, String fullName,
                            UrgencyLevel urgencyLevel);

    Optional<Patient> findPatient(String documentNumber);
    boolean           isRegistered(String documentNumber);
    Optional<Patient> attendNextUrgent();
    Collection<Patient> listByArrival();
    Collection<Patient> listByUrgency(UrgencyLevel level);
    boolean           discharge(String documentNumber);
    int               totalRegistered();
}
