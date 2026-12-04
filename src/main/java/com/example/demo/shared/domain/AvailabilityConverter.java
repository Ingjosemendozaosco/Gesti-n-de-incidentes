package com.example.demo.shared.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Locale;

/**
 * Traduce los estados antiguos guardados en PostgreSQL a los nuevos estados.
 * Así la app arranca aunque la base de datos tenga usuarios con FOCUS o IN_MEETING.
 */
@Converter
public class AvailabilityConverter implements AttributeConverter<Availability, String> {

    @Override
    public String convertToDatabaseColumn(Availability attribute) {
        return attribute == null ? null : attribute.name();
    }

    @Override
    public Availability convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return Availability.AVAILABLE;
        }
        try {
            return Availability.valueOf(dbData);
        } catch (IllegalArgumentException ex) {
            String legacy = dbData.toUpperCase(Locale.ROOT);
            return switch (legacy) {
                // "En código / No molestar" y "En reunión" pasan a ser "Resolviendo".
                case "FOCUS", "IN_MEETING", "MEETING" -> Availability.WORKING;
                case "AWAY" -> Availability.BUSY;
                default -> Availability.AVAILABLE;
            };
        }
    }
}
