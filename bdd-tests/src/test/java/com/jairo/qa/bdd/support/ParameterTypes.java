package com.jairo.qa.bdd.support;

import io.cucumber.java.ParameterType;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

/** Tipos propios para que los pasos reciban objetos y no texto. */
public class ParameterTypes {

    /** $32.39 → BigDecimal. Con double, 9.99 + 49.99 no da exactamente 59.98 (ver BUG-10). */
    @ParameterType("\\$(\\d+\\.\\d{2})")
    public BigDecimal precio(String amount) {
        return new BigDecimal(amount);
    }

    /** "Sauce Labs Backpack, Sauce Labs Onesie" → lista de productos. */
    @ParameterType("\"([^\"]+)\"")
    public List<String> productos(String names) {
        return Stream.of(names.split(",")).map(String::trim).toList();
    }
}
