package com.sendacafe.model;

public enum PaymentMethod {
    EFECTIVO("Efectivo"),
    TARJETA("Tarjeta"),
    TRANSFERENCIA("Transferencia / pago digital");

    private final String label;

    PaymentMethod(String label) { this.label = label; }
    public String getLabel() { return label; }
}
