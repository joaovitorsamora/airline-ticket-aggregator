package com.airline_ticket_aggregator.backend.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.OffsetDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;


class FlightTest {


	@ParameterizedTest
	@CsvSource({
	    "FL-001, LATAM, LA3456, GRU, GIG, 2026-10-19T10:00:00-03:00, 2026-10-19T11:05:00-03:00, 0, SCHEDULED",
	    "FL-002, GOL, G31234, CNF, SSA, 2026-10-20T14:30:00-03:00, 2026-10-20T17:15:00-03:00, 1, ON_TIME",
	    "FL-003, AZUL, AD4567, VCP, REC, 2026-11-01T08:00:00-03:00, 2026-11-01T11:20:00-03:00, 0, DELAYED"
	})
	@DisplayName("Should not throw exception when all fields are valid")
	void shouldNotThrowExceptionWhenAllFieldsAreValid(
	        String id,
	        String airline,
	        String flightNumber,
	        String origin,
	        String destination,
	        OffsetDateTime departureTime,
	        OffsetDateTime arrivalTime,
	        int stops,
	        FlightStatus status) {

	    Flight flight = assertDoesNotThrow(() ->
	        new Flight(id, airline, flightNumber, origin, destination, departureTime, arrivalTime, stops, status)
	    );

	    assertAll(
	        () -> assertEquals(id, flight.id()),
	        () -> assertEquals(airline, flight.airline()),
	        () -> assertEquals(flightNumber, flight.flightNumber()),
	        () -> assertEquals(origin, flight.origin()),
	        () -> assertEquals(destination, flight.destination()),
	        () -> assertEquals(departureTime, flight.departureTime()),
	        () -> assertEquals(arrivalTime, flight.arrivalTime()),
	        () -> assertEquals(stops, flight.stops()),
	        () -> assertEquals(status, flight.status())
	    );
	}


	@ParameterizedTest
	@CsvSource(value = {
	    "null, LATAM, LA3456, GRU, GIG, 2026-10-19T10:00:00-03:00, 2026-10-19T11:05:00-03:00, 0, SCHEDULED",
	    "'   ', LATAM, LA3456, GRU, GIG, 2026-10-19T10:00:00-03:00, 2026-10-19T11:05:00-03:00, 0, SCHEDULED",
	    "FL-001, '', LA3456, GRU, GIG, 2026-10-19T10:00:00-03:00, 2026-10-19T11:05:00-03:00, 0, SCHEDULED",
	    "FL-001, LATAM, ' ', GRU, GIG, 2026-10-19T10:00:00-03:00, 2026-10-19T11:05:00-03:00, 0, SCHEDULED",
	    "FL-001, LATAM, LA3456, GR, GIG, 2026-10-19T10:00:00-03:00, 2026-10-19T11:05:00-03:00, 0, SCHEDULED",
	    "FL-001, LATAM, LA3456, GRU, GRU, 2026-10-19T10:00:00-03:00, 2026-10-19T11:05:00-03:00, 0, SCHEDULED",
	    "FL-001, LATAM, LA3456, GRU, GIG, 2026-10-19T12:00:00-03:00, 2026-10-19T11:05:00-03:00, 0, SCHEDULED",
	    "FL-001, LATAM, LA3456, GRU, GIG, 2026-10-19T10:00:00-03:00, 2026-10-19T11:05:00-03:00, -1, SCHEDULED",
	    "FL-001, LATAM, LA3456, GRU, GIG, 2026-10-19T10:00:00-03:00, 2026-10-19T11:05:00-03:00, 0, null"
	}, nullValues = "null")
	@DisplayName("Should throw exception when any field is invalid")
	void shouldThrowExceptionWhenAnyFieldIsInvalid(
	        String id,
	        String airline,
	        String flightNumber,
	        String origin,
	        String destination,
	        OffsetDateTime departureTime,
	        OffsetDateTime arrivalTime,
	        int stops,
	        FlightStatus status) {

	    assertThrows(IllegalArgumentException.class, () ->
	        new Flight(id, airline, flightNumber, origin, destination, departureTime, arrivalTime, stops, status)
	    );
	}

		
	@ParameterizedTest
	@CsvSource({
	    "FL-001, LATAM, LA3456, gRu, GiG, 2026-10-19T10:00:00-03:00, 2026-10-19T11:05:00-03:00, 0, SCHEDULED",
	    "FL-002, GOL, G31234, Cnf, Ssa, 2026-10-20T14:30:00-03:00, 2026-10-20T17:15:00-03:00, 1, ON_TIME",
	    "FL-003, AZUL, AD4567, VcP, rEC, 2026-11-01T08:00:00-03:00, 2026-11-01T11:20:00-03:00, 0, DELAYED"
	})
	@DisplayName("Should ensure origin and destination airports are not in lowercase")
	void shouldEnsureOriginAndDestinationAirportsAreNotInLowercase(String id,
	        String airline,
	        String flightNumber,
	        String origin,
	        String destination,
	        OffsetDateTime departureTime,
	        OffsetDateTime arrivalTime,
	        int stops,
	        FlightStatus status){


		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
	        new Flight(id, airline, flightNumber, origin, destination, departureTime, arrivalTime, stops, status)
	    );

		assertEquals("Origin and Destination must be uppercase", ex.getMessage());

	}
}