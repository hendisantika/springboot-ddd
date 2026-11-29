package com.hendisantika.springbootddd.sharedmodel;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoneyTest {

    @Test
    void testIsGreaterThan() {
        Money base = new Money(8000);
        assertTrue(base.isGreaterThan(new Money(7000)));
        assertFalse(base.isGreaterThan(new Money(8000)));
    }

    @Test
    void testAdd() {
        Money base = new Money();
        assertEquals(BigDecimal.ZERO, base.getAmount());
        Money moneyToAdd = new Money(100);
        assertEquals(new Money(100), base.add(moneyToAdd));
    }
}