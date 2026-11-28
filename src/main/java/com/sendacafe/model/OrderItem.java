package com.sendacafe.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private CafeOrder order;

    @Column(nullable = false, length = 100)
    private String productName;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Enumerated(EnumType.STRING)
    @Column(name = "preparation_area", nullable = false, length = 20, columnDefinition = "varchar(20) default 'BARRA' not null")
    private PreparationArea preparationArea = PreparationArea.BARRA;

    protected OrderItem() { }

    public OrderItem(String productName, BigDecimal unitPrice, int quantity) {
        this(productName, unitPrice, quantity, PreparationArea.BARRA);
    }

    public OrderItem(String productName, BigDecimal unitPrice, int quantity, PreparationArea preparationArea) {
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        this.preparationArea = preparationArea == null ? PreparationArea.BARRA : preparationArea;
    }

    void setOrder(CafeOrder order) { this.order = order; }
    public Long getId() { return id; }
    public String getProductName() { return productName; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public BigDecimal getSubtotal() { return subtotal; }
    public PreparationArea getPreparationArea() { return preparationArea; }
}
