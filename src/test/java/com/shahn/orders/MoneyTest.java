package com.shahn.orders;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MoneyTest {

    @Test
    void format_positiveAmounts_formatsAsEgpWithCommaAndTwoDecimals() {
        assertEquals("EGP 1,234.50", Money.format(123450L));
        assertEquals("EGP 0.00", Money.format(0L));
        assertEquals("EGP 0.05", Money.format(5L));
        assertEquals("EGP 1,227.00", Money.format(122700L));
    }

    @Test
    void format_negativeAmounts_formatsMinusSignClearly() {
        assertEquals("-EGP 1,234.50", Money.format(-123450L));
    }
}
