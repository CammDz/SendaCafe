package com.sendacafe.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class CafeProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private boolean active = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "preparation_area", nullable = false, length = 20, columnDefinition = "varchar(20) default 'BARRA' not null")
    private PreparationArea preparationArea = PreparationArea.BARRA;

    protected CafeProduct() { }

    // Constructor conservado para compatibilidad con los datos de ejemplo existentes.
    public CafeProduct(String name, String description, BigDecimal price, boolean active) {
        this(name, description, price, active, PreparationArea.BARRA);
    }

    public CafeProduct(String name, String description, BigDecimal price, boolean active,
                       PreparationArea preparationArea) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.active = active;
        this.preparationArea = preparationArea == null ? PreparationArea.BARRA : preparationArea;
    }

    public void update(String name, String description, BigDecimal price, PreparationArea preparationArea) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.preparationArea = preparationArea == null ? PreparationArea.BARRA : preparationArea;
    }

    public void toggleActive() { this.active = !this.active; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public boolean isActive() { return active; }
    public PreparationArea getPreparationArea() { return preparationArea; }
}
