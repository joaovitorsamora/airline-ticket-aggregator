package com.airline_ticket_aggregator.backend.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AirportTest {

	@ParameterizedTest
	@CsvSource({
	    "GRU, São Paulo Guarulhos, São Paulo, BR, America/Sao_Paulo",
	    "GIG, Rio de Janeiro Galeão, Rio de Janeiro, BR, America/Sao_Paulo",
	    "BSB, Brasília International, Brasília, BR, America/Sao_Paulo",
	    "LIS, Lisbon Humberto Delgado, Lisbon, PT, Europe/Lisbon"
	})
	@DisplayName("Should not throw exception when all fields are valid")
	void shouldNotThrowExceptionWhenAllFieldsAreValid(String iata, String name, String city, String country, String timezone) {

	    Airport airport = assertDoesNotThrow(() ->
	        new Airport(iata, name, city, country, timezone)
	    );

	    assertAll(
	        () -> assertEquals(iata, airport.iata()),
	        () -> assertEquals(name, airport.name()),
	        () -> assertEquals(city, airport.city()),
	        () -> assertEquals(country, airport.country()),
	        () -> assertEquals(timezone, airport.timezone())
	    );
	}

	@ParameterizedTest(name = "Null field [{0}, {1}, {2}, {3}, {4}] should throw NullPointerException")
	@CsvSource(value = {
	    "null, São Paulo Guarulhos, São Paulo, BR, America/Sao_Paulo",
	    "GRU, null, São Paulo, BR, America/Sao_Paulo",
	    "GRU, São Paulo Guarulhos, null, BR, America/Sao_Paulo",
	    "GRU, São Paulo Guarulhos, São Paulo, null, America/Sao_Paulo",
	    "GRU, São Paulo Guarulhos, São Paulo, BR, null"
	}, nullValues = "null")
	@DisplayName("Should throw NullPointerException when any field is null")
	void shouldThrowNullPointerExceptionWhenAnyFieldIsNull(String iata, String name, String city, String country, String timezone) {

		assertThrows(NullPointerException.class, () ->
        	new Airport(iata, name, city, country, timezone)
    	);
	}
}