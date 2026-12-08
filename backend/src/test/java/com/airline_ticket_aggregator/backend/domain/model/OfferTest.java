package com.airline_ticket_aggregator.backend.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OfferTest {

    private Money defaultAdultPrice;
    private Money defaultChildPrice;

    @BeforeEach
    void setUp() {
        defaultAdultPrice = new Money(new BigDecimal("100.00"), "BRL");
        defaultChildPrice = new Money(new BigDecimal("70.00"), "BRL");
    }

    @Test
    @DisplayName("Should create a valid Offer when all fields are valid")
    void shouldCreateValidOffer() {
        Offer offer = assertDoesNotThrow(() -> 
            new Offer("OF-0031", "002dhhd", "Demo Viagens", defaultAdultPrice, defaultChildPrice, true, "https://ofertaTeste.com.br")
        );

        assertEquals("OF-0031", offer.id());
        assertEquals("002dhhd", offer.flightId());
        assertEquals("Demo Viagens", offer.partner());
        assertEquals(defaultAdultPrice, offer.adultPrice());
        assertEquals(defaultChildPrice, offer.childPrice());
        assertTrue(offer.available());
        assertEquals("https://ofertaTeste.com.br", offer.url());
    }

    @ParameterizedTest
    @CsvSource(value = {
        
        "null,    002dhhd, Demo Viagens, https://ofertaTeste.com.br",
        "OF-0031, null,    Demo Viagens, https://ofertaTeste.com.br",
        "OF-0031, 002dhhd, null,         https://ofertaTeste.com.br",
        "OF-0031, 002dhhd, Demo Viagens, null",
        
        "'   ',   002dhhd, Demo Viagens, https://ofertaTeste.com.br",
        "OF-0031, '   ',   Demo Viagens, https://ofertaTeste.com.br",
        "OF-0031, 002dhhd, '   ',        https://ofertaTeste.com.br",
        "OF-0031, 002dhhd, Demo Viagens, '   '"
    }, nullValues = "null")
    @DisplayName("Should throw exception when text fields are null or blank")
    void shouldThrowExceptionWhenTextFieldsAreNullOrBlank(String id, String flightId, String partner, String url) {
        assertThrows(IllegalArgumentException.class, () -> 
            new Offer(id, flightId, partner, defaultAdultPrice, defaultChildPrice, true, url)
        );
    }

    @Test
    @DisplayName("Should throw exception when adultPrice or childPrice is null")
    void shouldThrowExceptionWhenPricesAreNull() {
        assertThrows(IllegalArgumentException.class, () -> 
            new Offer("OF-0031", "002dhhd", "Demo Viagens", null, defaultChildPrice, true, "https://ofertaTeste.com.br")
        );

        assertThrows(IllegalArgumentException.class, () -> 
            new Offer("OF-0031", "002dhhd", "Demo Viagens", defaultAdultPrice, null, true, "https://ofertaTeste.com.br")
        );
    }

    @Test
    @DisplayName("Should throw exception when adultPrice and childPrice have different currencies")
    void shouldThrowExceptionWhenCurrenciesAreDifferent() {
        Money adultPriceUSD = new Money(new BigDecimal("100.00"), "USD");
        Money childPriceBRL = new Money(new BigDecimal("70.00"), "BRL");

        assertThrows(IllegalArgumentException.class, () -> 
            new Offer("OF-0031", "002dhhd", "Demo Viagens", adultPriceUSD, childPriceBRL, true, "https://ofertaTeste.com.br")
        );
    }
}
