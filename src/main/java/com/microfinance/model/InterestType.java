package com.microfinance.model;

public enum InterestType {
    FLAT("Flat rate"),
    REDUCING_BALANCE("Reducing balance");

    private final String label;

    InterestType(String label) { this.label = label; }

    public String getLabel() { return label; }
}
