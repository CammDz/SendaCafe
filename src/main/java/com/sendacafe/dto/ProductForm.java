package com.sendacafe.dto;

import com.sendacafe.model.PreparationArea;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;

public class ProductForm {
    private Long id;
    @NotBlank(message = "Escribe el nombre del producto.")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres.")
    private String name;
    @Size(max = 500, message = "La descripción no puede superar 500 caracteres.")
    private String description;
    @NotNull(message = "Indica el precio.")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor que cero.")
    @Digits(integer = 10, fraction = 2, message = "Usa máximo 10 dígitos y 2 decimales.")
    private BigDecimal price;
    @NotNull(message = "Selecciona el área de preparación.")
    private PreparationArea preparationArea = PreparationArea.BARRA;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public PreparationArea getPreparationArea() { return preparationArea; }
    public void setPreparationArea(PreparationArea preparationArea) { this.preparationArea = preparationArea; }
}
