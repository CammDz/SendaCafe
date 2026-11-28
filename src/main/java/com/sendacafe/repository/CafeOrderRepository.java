package com.sendacafe.repository;

import com.sendacafe.model.CafeOrder;
import com.sendacafe.model.OrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CafeOrderRepository extends JpaRepository<CafeOrder, Long> {
    @EntityGraph(attributePaths = {"items"})
    List<CafeOrder> findByCustomer_UsernameOrderByCreatedAtDesc(String username);

    @EntityGraph(attributePaths = {"customer"})
    Optional<CafeOrder> findWithCustomerById(Long id);

    @EntityGraph(attributePaths = {"items", "customer", "cashier", "barista", "waiter"})
    List<CafeOrder> findByStatusOrderByCreatedAtAsc(OrderStatus status);

    @EntityGraph(attributePaths = {"items", "customer", "cashier", "barista", "waiter"})
    List<CafeOrder> findByStatusInOrderByCreatedAtAsc(Collection<OrderStatus> statuses);

    @EntityGraph(attributePaths = {"items", "customer", "cashier", "barista", "waiter"})
    List<CafeOrder> findAllByOrderByCreatedAtDesc();

    long countByStatus(OrderStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from CafeOrder o where o.id = :id")
    Optional<CafeOrder> findByIdForUpdate(@Param("id") Long id);
}
