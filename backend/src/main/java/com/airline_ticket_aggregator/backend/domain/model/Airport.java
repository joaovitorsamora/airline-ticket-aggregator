package com.airline_ticket_aggregator.backend.domain.model;

import java.util.Objects;
import java.util.Set;
import java.util.TimeZone;
import java.util.regex.Pattern;

public record Airport(String iata, String name, String city, String country, String timezone){

    private static final Pattern VALID_IATA = Pattern.compile("[A-Z]{3}");
    private static final Pattern VALID_COUNTRY = Pattern.compile("[A-Z]{2}");

    public Airport{
		Objects.requireNonNull(iata, "IATA code cannot be null");
        Objects.requireNonNull(name, "Airport name cannot be null");
        Objects.requireNonNull(city, "City cannot be null");
        Objects.requireNonNull(country, "Country code cannot be null");
        Objects.requireNonNull(timezone, "Timezone cannot be null");

		if (iata.isBlank()) {
            throw new IllegalArgumentException("IATA code cannot be blank");
        }
        if (name.isBlank()) {
            throw new IllegalArgumentException("Airport name cannot be blank");
        }
        if (city.isBlank()) {
            throw new IllegalArgumentException("City cannot be blank");
        }
        if (country.isBlank()) {
            throw new IllegalArgumentException("Country code cannot be blank");
        }
        if (timezone.isBlank()) {
            throw new IllegalArgumentException("Timezone cannot be blank");
        }

        if (!Set.of(TimeZone.getAvailableIDs()).contains(timezone)) {
            throw new IllegalArgumentException("Invalid time zone ID: '" + timezone + "'");
        }

        if (!VALID_COUNTRY.matcher(country).matches()) {
            throw new IllegalArgumentException("Country code must be exactly 2 characters and only letters");
        }

        if (!VALID_IATA.matcher(iata).matches()) {
            throw new IllegalArgumentException("IATA code must be exactly 3 characters and only letters");
        }
        country = country.trim().toUpperCase();
        iata = iata.trim().toUpperCase();
	}
}