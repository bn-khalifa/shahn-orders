package com.shahn.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Owner: M1 (SHAHN-6).
 */
class CustomerTest {

    // Valid customers (taken from data/orders_import.csv)
    private Customer aya;              // 01012345678, "Aya Hassan"
    private Customer ayaLowerCase;     // same phone, name written differently (line 6, SO-1005)
    private Customer ayaShortName;     // same phone, another name variant (line 17, SO-1015)
    private Customer omar;             // different phone

    // Invalid phones: these can't become Customer objects, the constructor throws
    private String tenDigitPhone;      // the brief's example (line 15, SO-1012)
    private String twelveDigitPhone;
    private String phoneWithLetter;
    private String phoneWithDash;
    private String phoneWithSpaces;    // untrimmed, like line 10 (SO-1008) before trimming
    private String emptyPhone;

    @BeforeEach
    void setUp() {
        aya = new Customer("01012345678", "Aya Hassan");
        ayaLowerCase = new Customer("01012345678", "aya hassan");
        ayaShortName = new Customer("01012345678", "Aya H.");
        omar = new Customer("01198765432", "Omar Khaled");

        tenDigitPhone = "0101234567";
        twelveDigitPhone = "010123456789";
        phoneWithLetter = "0101234567a";
        phoneWithDash = "010-1234567";
        phoneWithSpaces = " 01234567890 ";
        emptyPhone = "";
    }

    @Test
    void customerIsTheSameIfPhoneNumberMatches() {
        assertEquals(aya, ayaLowerCase);
        assertEquals(aya.hashCode(), ayaLowerCase.hashCode());
    }

    @Test
    void customerIsNotTheSameIfPhoneNumberIsDifferent() {
        assertNotEquals(aya, omar);
    }

    @Test
    void hashSetCountsSamePhoneOnce() {
        Set<Customer> customers = new HashSet<>();
        customers.add(aya);
        customers.add(ayaLowerCase);
        customers.add(ayaShortName);
        customers.add(omar);
        assertEquals(2, customers.size());
    }

    @Test
    void phoneNumberIsInvalidIfMoreThan11Digits() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Customer(twelveDigitPhone, "Mohammed"));
        assertEquals("Phone must be 11 digits: 010123456789", e.getMessage());
    }

    @Test
    void tenDigitPhoneIsRejectedWithExactMessage() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Customer(tenDigitPhone, "Hana Ibrahim"));
        assertEquals("Phone must be 11 digits: 0101234567", e.getMessage());
    }

    @Test
    void phoneWithLetterIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Customer(phoneWithLetter, "Mohammed"));
        assertEquals("Phone must be 11 digits: 0101234567a", e.getMessage());
    }

    @Test
    void phoneWithDashIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Customer(phoneWithDash, "Mohammed"));
        assertEquals("Phone must be 11 digits: 010-1234567", e.getMessage());
    }

    @Test
    void untrimmedPhoneIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Customer(phoneWithSpaces, "Mona Adel"));
        assertEquals("Phone must be 11 digits:  01234567890 ", e.getMessage());
    }

    @Test
    void emptyPhoneIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Customer(emptyPhone, "Mohammed"));
        assertEquals("Phone must be 11 digits: ", e.getMessage());
    }

    @Test
    void nullPhoneIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Customer(null, "Mohammed"));
        assertEquals("Phone is required", e.getMessage());
    }
}
