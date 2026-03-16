package com.workshop.patients;

import com.workshop.patients.benchmark.PatientBenchmark;
import com.workshop.patients.model.UrgencyLevel;
import com.workshop.patients.model.Patient;
import com.workshop.patients.repository.PatientRepositoryImpl;
import com.workshop.patients.service.PatientService;
import com.workshop.patients.service.PatientServiceImpl;

import java.util.Optional;

/**
 * Punto de entrada — Escenario 1: Sistema de Registro de Pacientes.
 *
 * Ejecuta primero una demostración funcional y luego el benchmark.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("═".repeat(60));
        System.out.println("  A2 Collections — Escenario 1: Registro de Pacientes");
        System.out.println("═".repeat(60));

        // ── Wiring manual (sin framework DI) ─────────────────────────────
        PatientRepositoryImpl repo = new PatientRepositoryImpl();
        PatientService service = new PatientServiceImpl(repo);

        // ── Demo funcional ────────────────────────────────────────────────
        System.out.println("\n--- Registrando pacientes ---");

        service.registerPatient("1234567890", "Carlos Garcia",    UrgencyLevel.MEDIA);
        service.registerPatient("0987654321", "Maria Lopez",      UrgencyLevel.CRITICA);
        service.registerPatient("1122334455", "Juan Martinez",    UrgencyLevel.BAJA);
        service.registerPatient("5566778899", "Ana Rodriguez",    UrgencyLevel.ALTA);
        service.registerPatient("9988776655", "Pedro Hernandez",  UrgencyLevel.CRITICA);

        System.out.println("Total registrados: " + service.totalRegistered());

        // ── Búsqueda por documento ────────────────────────────────────────
        System.out.println("\n--- Búsqueda por documento ---");
        Optional<Patient> found = service.findPatient("1234567890");
        found.ifPresent(p -> System.out.println("Encontrado: " + p));

        // ── Evitar duplicados ─────────────────────────────────────────────
        System.out.println("\n--- Intento de duplicado ---");
        try {
            service.registerPatient("1234567890", "Otro Nombre", UrgencyLevel.BAJA);
        } catch (IllegalStateException e) {
            System.out.println("Duplicado rechazado correctamente: " + e.getMessage());
        }

        // ── Triage por urgencia ───────────────────────────────────────────
        System.out.println("\n--- Atendiendo por urgencia (CRITICA primero) ---");
        for (int i = 0; i < 5; i++) {
            service.attendNextUrgent().ifPresent(p ->
                System.out.printf("  Atendido: %-20s [%s]%n",
                    p.getFullName(), p.getUrgencyLevel()));
        }

        // ── Listar por orden de llegada ───────────────────────────────────
        System.out.println("\n--- Pacientes en orden de llegada ---");
        service.listByArrival().forEach(p ->
            System.out.printf("  %s — %s%n", p.getDocumentNumber(), p.getFullName()));

        // ── Benchmark ─────────────────────────────────────────────────────
        PatientBenchmark.run();
    }
}
