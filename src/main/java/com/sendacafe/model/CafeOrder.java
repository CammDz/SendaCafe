package com.sendacafe.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cafe_orders")
public class CafeOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private AppUser customer;

    @Column(nullable = false, length = 30)
    private String tableNumber;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private OrderStatus status;

    // Nullable para permitir que las órdenes creadas en Sprint 1/2 sigan
    // cargándose después de actualizar el esquema. Las órdenes nuevas siempre
    // calculan estos importes desde addItem().
    @Column(precision = 12, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "service_charge", precision = 12, scale = 2)
    private BigDecimal serviceCharge = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 25)
    private PaymentMethod paymentMethod;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cashier_id")
    private AppUser cashier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "barista_id")
    private AppUser barista;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "waiter_id")
    private AppUser waiter;

    // Marcas operativas utilizadas por el seguimiento y la auditoría de tiempos del Sprint 3.
    private LocalDateTime paidAt;
    private LocalDateTime preparationStartedAt;
    private LocalDateTime readyAt;
    private LocalDateTime deliveredAt;

    private LocalDateTime cancelledAt;

    @Column(length = 250)
    private String cancellationReason;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    protected CafeOrder() { }

    public CafeOrder(AppUser customer, String tableNumber) {
        this.customer = customer;
        this.tableNumber = tableNumber;
        this.createdAt = LocalDateTime.now();
        this.status = OrderStatus.RECIBIDO_SIN_PAGAR;
        this.total = BigDecimal.ZERO;
    }

    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
        subtotal = subtotal.add(item.getSubtotal());
        recalculateTotal();
    }

    private void recalculateTotal() {
        serviceCharge = subtotal.multiply(new BigDecimal("0.10")).setScale(2, java.math.RoundingMode.HALF_UP);
        total = subtotal.add(serviceCharge).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    public void confirmPayment(PaymentMethod method, AppUser cashier, LocalDateTime at) {
        requireStatus(OrderStatus.RECIBIDO_SIN_PAGAR, "Solo se puede cobrar un pedido pendiente de pago.");
        if (method == null) throw new IllegalArgumentException("Selecciona un método de pago.");
        this.paymentMethod = method;
        this.cashier = cashier;
        this.paidAt = at;
        this.status = OrderStatus.PAGADO;
    }

    public void startPreparation(AppUser barista, LocalDateTime at) {
        requireStatus(OrderStatus.PAGADO, "Solo se puede iniciar la preparación de un pedido pagado.");
        this.barista = barista;
        this.preparationStartedAt = at;
        this.status = OrderStatus.EN_PREPARACION;
    }

    public void markReady(AppUser barista, LocalDateTime at) {
        requireStatus(OrderStatus.EN_PREPARACION, "El pedido debe estar en preparación antes de marcarlo como listo.");
        this.barista = barista;
        this.readyAt = at;
        this.status = OrderStatus.LISTO_PARA_ENTREGA;
    }

    public void confirmDelivery(AppUser waiter, LocalDateTime at) {
        requireStatus(OrderStatus.LISTO_PARA_ENTREGA, "Solo se puede entregar un pedido que esté listo.");
        this.waiter = waiter;
        this.deliveredAt = at;
        this.status = OrderStatus.ENTREGADO;
    }

    public void cancel(String reason, LocalDateTime at) {
        if (status != OrderStatus.RECIBIDO_SIN_PAGAR && status != OrderStatus.PAGADO) {
            throw new IllegalStateException("El pedido solo puede cancelarse antes de iniciar la preparación.");
        }
        this.cancellationReason = (reason == null || reason.isBlank()) ? "Cancelado por el cliente" : reason.trim();
        if (this.cancellationReason.length() > 250) {
            throw new IllegalArgumentException("El motivo de cancelación no puede superar 250 caracteres.");
        }
        this.cancelledAt = at;
        this.status = OrderStatus.CANCELADO;
    }

    private void requireStatus(OrderStatus expected, String message) {
        if (this.status != expected) throw new IllegalStateException(message);
    }

    public Long getId() { return id; }
    public AppUser getCustomer() { return customer; }
    public String getTableNumber() { return tableNumber; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public OrderStatus getStatus() { return status; }
    public BigDecimal getSubtotal() { return subtotal == null ? total : subtotal; }
    public BigDecimal getServiceCharge() { return serviceCharge == null ? BigDecimal.ZERO : serviceCharge; }
    public BigDecimal getTotal() { return total; }
    public List<OrderItem> getItems() { return items; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public AppUser getCashier() { return cashier; }
    public AppUser getBarista() { return barista; }
    public AppUser getWaiter() { return waiter; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public LocalDateTime getPreparationStartedAt() { return preparationStartedAt; }
    public LocalDateTime getReadyAt() { return readyAt; }
    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public LocalDateTime getCancelledAt() { return cancelledAt; }
    public String getCancellationReason() { return cancellationReason; }
}
