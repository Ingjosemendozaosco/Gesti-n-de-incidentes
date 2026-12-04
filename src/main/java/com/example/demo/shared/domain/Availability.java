package com.example.demo.shared.domain;

/**
 * Estado de disponibilidad del equipo. Se calcula automáticamente a partir de
 * los tickets asignados y de la sesión activa; el usuario no lo edita a mano.
 */
public enum Availability {
    /** Sin tickets activos ni documentación pendiente. */
    AVAILABLE("Disponible", "available"),
    /** Trabajando en uno o varios tickets (o con el cronómetro en marcha). */
    WORKING("Resolviendo", "working"),
    /** Generando documentación / revisión de tickets aún no resueltos. */
    BUSY("Ocupado", "busy"),
    /** Sin sesión iniciada (o usuario dado de baja). */
    OFFLINE("Desconectado", "offline");

    private final String label;
    private final String key;

    Availability(String label, String key) {
        this.label = label;
        this.key = key;
    }

    public String getLabel() {
        return label;
    }

    public String getKey() {
        return key;
    }
}
