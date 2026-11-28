package com.ecommerce.clickkart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PricingTest {

    @Test
    void emptyCartHasNoShipping() {
        assertEquals(0, BigDecimal.ZERO.compareTo(Pricing.shipping(BigDecimal.ZERO)));
    }

    @Test
    void belowThresholdPaysShipping() {
        assertEquals(0, new BigDecimal("40").compareTo(Pricing.shipping(new BigDecimal("498"))));
    }

    @Test
    void atOrAboveThresholdShipsFree() {
        assertEquals(0, BigDecimal.ZERO.compareTo(Pricing.shipping(new BigDecimal("499"))));
        assertEquals(0, BigDecimal.ZERO.compareTo(Pricing.shipping(new BigDecimal("5000"))));
    }
}
