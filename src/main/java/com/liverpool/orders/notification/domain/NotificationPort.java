package com.liverpool.orders.notification.domain;

import java.math.BigDecimal;

/**
 * Port hacia el Microservicio de Notificaciones externo.
 * Implementación de producción publica en RabbitMQ/Kafka para garantizar el SLA de 5 min.
 */
public interface NotificationPort {
    void notifyOrderCreated(String orderId, String userEmail, BigDecimal totalAmount);
}
