package com.ecommerce.clickkart.service;

import java.math.BigDecimal;

public final class Pricing {

    public static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("499");
    public static final BigDecimal SHIPPING_FEE = new BigDecimal("40");

    private Pricing() {
    }

    public static BigDecimal shipping(BigDecimal subtotal) {
        if (subtotal.signum() == 0 || subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            return BigDecimal.ZERO;
        }
        return SHIPPING_FEE;
    }
}
