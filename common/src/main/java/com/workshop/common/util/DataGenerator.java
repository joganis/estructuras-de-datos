package com.workshop.common.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Generador de datos sintéticos para benchmarking.
 *
 * DISEÑO: Clase utilitaria con métodos estáticos (no instanciable).
 * No requiere dependencias externas — solo java.util.Random.
 *
 * Genera datos realistas usando arrays de nombres/categorías predefinidos
 * combinados con sufijos numéricos aleatorios para garantizar diversidad
 * sin colisiones en los tamaños de prueba más grandes (100.000 registros).
 *
 * Principio SRP: esta clase SOLO genera datos. No los valida ni procesa.
 */
public final class DataGenerator {

    // Constructor privado — clase utilitaria, no instanciable
    private DataGenerator() {
        throw new UnsupportedOperationException("Utility class");
    }

    // ─── Pools de datos base ─────────────────────────────────────────────────

    private static final String[] FIRST_NAMES = {
        "Carlos", "Maria", "Juan", "Ana", "Pedro", "Laura", "Luis", "Sofia",
        "Jorge", "Valentina", "Andres", "Daniela", "Miguel", "Camila", "David",
        "Isabella", "Felipe", "Natalia", "Santiago", "Juliana", "Alejandro",
        "Paula", "Nicolas", "Carolina", "Sebastian", "Diana", "Ricardo", "Monica"
    };

    private static final String[] LAST_NAMES = {
        "Garcia", "Martinez", "Rodriguez", "Lopez", "Gonzalez", "Hernandez",
        "Perez", "Sanchez", "Ramirez", "Torres", "Flores", "Rivera", "Gomez",
        "Diaz", "Morales", "Jimenez", "Ruiz", "Alvarez", "Romero", "Vargas",
        "Castro", "Ortiz", "Ramos", "Gutierrez", "Chavez", "Reyes", "Medina"
    };

    private static final String[] PRODUCT_ADJECTIVES = {
        "Ultra", "Pro", "Max", "Elite", "Smart", "Basic", "Premium", "Super",
        "Lite", "Plus", "Mini", "Mega", "Eco", "Sport", "Classic", "Turbo"
    };

    private static final String[] PRODUCT_NOUNS = {
        "Monitor", "Teclado", "Mouse", "Laptop", "Tablet", "Auricular",
        "Camara", "Impresora", "Bocina", "Cargador", "Cable", "Hub",
        "Silla", "Escritorio", "Lampara", "Mochila", "Funda", "Soporte"
    };

    private static final String[] CATEGORIES = {
        "Electronica", "Perifericos", "Accesorios", "Computacion",
        "Mobiliario", "Audio", "Video", "Redes", "Gaming", "Oficina"
    };

    private static final String[] ADDRESSES = {
        "Calle 1 #10-20", "Carrera 5 #15-30", "Avenida 3 #22-45",
        "Transversal 7 #8-12", "Diagonal 9 #33-67", "Calle 20 #5-8"
    };

    private static final String[] CITIES = {
        "Bogota", "Medellin", "Cali", "Barranquilla", "Cartagena",
        "Bucaramanga", "Manizales", "Pereira", "Armenia", "Ibague"
    };

    // ─── Generadores de IDs únicos ────────────────────────────────────────────

    /**
     * Genera un número de documento único con prefijo numérico.
     * Garantiza unicidad para n hasta ~900 millones.
     */
    public static String generateDocumentNumber(Random random, int index) {
        // Combina índice con sufijo aleatorio para garantizar unicidad
        return String.format("%010d", (long) index * 1000 + random.nextInt(999) + 1);
    }

    /**
     * Genera un código SKU de producto único.
     * Formato: CAT-XXXXXX (categoría-código numérico)
     */
    public static String generateProductCode(Random random, int index) {
        String category = CATEGORIES[index % CATEGORIES.length].substring(0, 3).toUpperCase();
        return String.format("%s-%07d", category, index + 1);
    }

    /** Genera un UUID para solicitudes de taxi */
    public static String generateRequestId() {
        return UUID.randomUUID().toString();
    }

    // ─── Generadores de nombres/descripciones ────────────────────────────────

    public static String generateFullName(Random random) {
        return FIRST_NAMES[random.nextInt(FIRST_NAMES.length)] + " "
            + LAST_NAMES[random.nextInt(LAST_NAMES.length)];
    }

    public static String generateProductName(Random random) {
        return PRODUCT_ADJECTIVES[random.nextInt(PRODUCT_ADJECTIVES.length)] + " "
            + PRODUCT_NOUNS[random.nextInt(PRODUCT_NOUNS.length)];
    }

    public static String generateCategory(Random random) {
        return CATEGORIES[random.nextInt(CATEGORIES.length)];
    }

    /**
     * Precio aleatorio entre min y max, redondeado a 2 decimales.
     */
    public static double generatePrice(Random random, double min, double max) {
        double raw = min + (max - min) * random.nextDouble();
        return Math.round(raw * 100.0) / 100.0;
    }

    public static String generateAddress(Random random) {
        return ADDRESSES[random.nextInt(ADDRESSES.length)] + ", "
            + CITIES[random.nextInt(CITIES.length)];
    }

    // ─── Lotes de IDs para pruebas de búsqueda ───────────────────────────────

    /**
     * Genera una lista de n documentos únicos para pacientes.
     * Se garantiza no-duplicados usando el índice como semilla.
     */
    public static List<String> generatePatientDocuments(int n) {
        Random random = new Random(42); // Semilla fija para reproducibilidad
        List<String> docs = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            docs.add(generateDocumentNumber(random, i));
        }
        return docs;
    }

    /**
     * Genera lista de códigos de producto únicos.
     */
    public static List<String> generateProductCodes(int n) {
        Random random = new Random(42);
        List<String> codes = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            codes.add(generateProductCode(random, i));
        }
        return codes;
    }

    /**
     * Genera lista de IDs de solicitudes de taxi.
     */
    public static List<String> generateRequestIds(int n) {
        List<String> ids = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            ids.add(generateRequestId());
        }
        return ids;
    }
}
