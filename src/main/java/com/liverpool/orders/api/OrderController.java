package com.liverpool.orders.api;

import com.liverpool.orders.order.application.OrderService;
import com.liverpool.orders.order.application.dto.CreateOrderRequest;
import com.liverpool.orders.order.application.dto.OrderSearchResult;
import com.liverpool.orders.order.application.dto.OrderSummaryResponse;
import com.liverpool.orders.shared.dto.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Gestión de pedidos")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Crear pedido", description = "Crea un pedido vinculado a un usuario existente y dispara notificación asíncrona")
    public ResponseEntity<OrderSummaryResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener pedido por ID", description = "Retorna id, fecha, nombre del usuario y monto total")
    public ResponseEntity<OrderSummaryResponse> findById(@PathVariable String id) {
        return ResponseEntity.ok(orderService.findById(id));
    }

    @GetMapping("/search")
    @Operation(summary = "Buscar pedidos por nombre de producto", description = "Búsqueda full-text con índice de texto MongoDB, paginada")
    public ResponseEntity<PagedResponse<OrderSearchResult>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, Math.min(size, 100));
        return ResponseEntity.ok(orderService.searchByProductName(q, pageable));
    }
}
