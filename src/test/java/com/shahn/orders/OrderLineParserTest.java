package com.shahn.orders;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderLineParserTest {

    private final OrderLineParser parser = new OrderLineParser();

    @Test
    void parsesValidOrderLine() {
        ParsedLine result = parser.parse(
                "SO-1001,01012345678,Ahmed Ali,SH-101,2,PAID");

        assertEquals("SO-1001", result.orderId());
        assertEquals("01012345678", result.customerPhone());
        assertEquals("Ahmed Ali", result.customerName());
        assertEquals("SH-101", result.sku());
        assertEquals(2, result.quantity());
        assertEquals(OrderStatus.PAID, result.status());
    }

    @Test
    void trimsAllFieldsAndPreservesSpacesInsideNames() {
        ParsedLine result = parser.parse(
                "SO-1008, 01234567890 ,Mona  Adel , SH-401 , 2 , paid");

        assertEquals("SO-1008", result.orderId());
        assertEquals("01234567890", result.customerPhone());
        assertEquals("Mona  Adel", result.customerName());
        assertEquals("SH-401", result.sku());
        assertEquals(2, result.quantity());
        assertEquals(OrderStatus.PAID, result.status());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "SO-1019,01198765432,Omar Khaled,SH-401,1 | Expected 6 fields but got 5",
            "SO-1001,01012345678,Ahmed,SH-101,2,PAID,extra | Expected 6 fields but got 7",
            "SO-1009,01098765432,Karim Mostafa,SH-103,two,NEW | Quantity is not a number: two",
            "SO-1001,01012345678,Ahmed,SH-101,1.5,PAID | Quantity is not a number: 1.5",
            "SO-1020,01066778899,Nour El Din,SH-301,1,RETURNED | Unknown status: RETURNED",
            "SO-1001,01012345678,Ahmed,SH-101,2,invalid | Unknown status: INVALID"
    })
    void rejectsInvalidLinesWithExactReason(String line, String expectedMessage) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(line));

        assertEquals(expectedMessage, exception.getMessage());
    }

    @ParameterizedTest
    @CsvSource({
            "new, NEW",
            "paid, PAID",
            "shipped, SHIPPED",
            "delivered, DELIVERED",
            "cancelled, CANCELLED"
    })
    void acceptsLowercaseStatuses(String input, OrderStatus expected) {
        ParsedLine result = parser.parse(
                "SO-1001,01012345678,Ahmed,SH-101,2," + input);

        assertEquals(expected, result.status());
    }

    @Test
    void treatsEmptyStatusAsAnUnknownStatus() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("SO-1001,01012345678,Ahmed,SH-101,2,"));

        assertEquals("Unknown status: ", exception.getMessage());
    }

    @Test
    void leavesPhoneValidationToCustomer() {
        ParsedLine result = parser.parse(
                "SO-1001,0101234567,Ahmed,SH-101,2,PAID");

        assertEquals("0101234567", result.customerPhone());
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, -1 })
    void leavesNonPositiveQuantityValidationToOrder(int quantity) {
        ParsedLine result = parser.parse(
                "SO-1001,01012345678,Ahmed,SH-101," + quantity + ",PAID");

        assertEquals(quantity, result.quantity());
    }
}
