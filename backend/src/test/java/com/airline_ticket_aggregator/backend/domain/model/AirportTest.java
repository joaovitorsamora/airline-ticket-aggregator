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



	@ParameterizedTest
	@CsvSource(value = {
	    "null, São Paulo Guarulhos, São Paulo, BR, null",
	    "GIG, Rio de Janeiro Galeão, Rio de Janeiro, '  ', America/Sao_Paulo",
	    "'    ', Brasília International, null, BR, America/Sao_Paulo",
	    "LI, Lisbon Humberto Delgado , Lisbo, '      ', Europe/Lisbon"
	}, nullValues = "null")

	
	@DisplayName("Should throw exception when any field is invalid")
	void shouldThrowExceptionWhenAnyFieldIsInvalid(String iata, String name, String city, String country, String timezone) {

	    assertThrows(IllegalArgumentException.class, () ->
	        new Airport(iata, name, city, country, timezone)
	    );
	}
	

}