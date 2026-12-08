package com.airline_ticket_aggregator.backend.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;


class MoneyTest {
	private Money money;

	@BeforeEach
	void setUp(){
		BigDecimal amount = new BigDecimal("270.00");


		money = new Money(amount, "BRL");
	}

	@ParameterizedTest
	@CsvSource(value = {
	    "null, '  '",
	    "null, USD",
	    "540.00, ''",
	    "-10.00, BRL"
	}, nullValues = "null")
	@DisplayName("Should throw exception when creating Money with invalid amount or currency")
	void shouldThrowExceptionWhenCreatingInvalidMoney(BigDecimal amount, String currency) {
	    assertThrows(IllegalArgumentException.class, () -> {
	        new Money(amount, currency);
	    });
	}

	@ParameterizedTest
	@CsvSource({
	    "270.006, 270.01", 
	    "270.004, 270.00", 
	    "270.005, 270.01", 
	    "270,     270.00"  
	})
	@DisplayName("Should ensure that money amount has exactly two decimal places")
	void shouldEnsureMoneyAmountHasTwoDecimalPlaces(BigDecimal inputAmount, BigDecimal expectedAmount) {
	  
	    Money unroundedMoney = new Money(inputAmount, "BRL");

	 
	    assertEquals(0, expectedAmount.compareTo(unroundedMoney.amount()), 
	        "Money amount needs to have exactly two decimal places");
	}

@ParameterizedTest
@CsvSource({
    "270.00, 270.00, BRL, 540.00", 
    "100.50, 50.25,  USD, 150.75", 
    "0.00,   270.00, EUR, 270.00", 
    "300.00, 240.00, YEN, 540.00"  
})
	@DisplayName("plus() should sum two money amounts of the same currency")
	void shouldSumTwoMoneyAmountsOfTheSameCurrency(BigDecimal amount1, BigDecimal amount2, String currency, BigDecimal expectedValue) {
	    
	    Money money1 = new Money(amount1, currency);
	    Money money2 = new Money(amount2, currency);

	    Money result = money1.plus(money2);

	   assertAll(
	        () -> assertEquals(expectedValue, result.amount()),
	        () -> assertEquals(currency, result.currency())
	    );
	   
	}


	@Test
	@DisplayName("plus() should throw exception when sum amount of different currency")
	void shouldThrowExceptionWhenSumAmountByDifferentCurrency() {

		BigDecimal amount = new BigDecimal("270.00");
	 
	    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
	        money.plus(new Money(amount, "USD"));
	    });

	    assertEquals("Cannot sum different currencies", ex.getMessage());
	}

	@ParameterizedTest
	@CsvSource({
	    "3, 810.00",
	    "0, 0.00",   
	    "1, 270.00"
	})
	@DisplayName("multiply() should multiply money amount by a non-negative factor")
	void shouldMultiplyMoneyByNonNegativeFactor(int factor, BigDecimal expectedValue) {
	    
	    Money result = money.multiply(factor);

	  
	    assertEquals(0, expectedValue.compareTo(result.amount()));
	}

	@Test
	@DisplayName("multiply() should throw exception when factor is negative")
	void shouldThrowExceptionWhenMultiplyingByNegativeFactor() {
	 
	    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
	        money.multiply(-3);
	    });

	    assertEquals("Multiplication factor cannot be negative", ex.getMessage());
	}


	@ParameterizedTest
	@CsvSource({
	    "540.00, 540.00, 0",
	    "600.00, 540.00, 1",
	    "500.00, 540.00, -1"
	})
	@DisplayName("compareTo() should compare two amounts with the same currency")
	void shouldCompareAmountsWithSameCurrency(BigDecimal amount1, BigDecimal amount2, int expectedResult) {
	    Money money1 = new Money(amount1, "USD");
	    Money money2 = new Money(amount2, "USD");

	    int result = assertDoesNotThrow(() -> money1.compareTo(money2));

	    assertEquals(expectedResult, result);
	}


	@ParameterizedTest
	@CsvSource({
	    "BRL",
	    "EUR"
	})
	@DisplayName("compareTo() should throw exception when comparing different currencies")
	void shouldThrowExceptionWhenComparingDifferentCurrencies(String otherCurrency) {
	    Money usdMoney = new Money(new BigDecimal("540.00"), "USD");
	    Money otherMoney = new Money(new BigDecimal("540.00"), otherCurrency);

	    assertThrows(IllegalArgumentException.class, () -> {
	        usdMoney.compareTo(otherMoney);
	    });
	}

}