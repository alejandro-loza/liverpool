package com.liverpool.orders.notification.infrastructure;

import com.liverpool.orders.notification.domain.NotificationPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Mock para desarrollo local. En producción se reemplaza por un adaptador que publica
 * en RabbitMQ (exchange: orders.events, routing-key: order.created) o Kafka (topic: order-events).
 * El consumer del Microservicio de Notificaciones consume el mensaje y llama al cliente,
 * garantizando el SLA de 5 minutos mediante la durabilidad del broker.
 */
@Slf4j
@Component
public class MockNotificationAdapter implements NotificationPort {

    @Override
    @Async("notificationExecutor")
    public void notifyOrderCreated(String orderId, String userEmail, BigDecimal totalAmount) {
        log.info("[NOTIFICATION] Order {} created — notifying {} (total: {})", orderId, userEmail, totalAmount);
        // Production: rabbitTemplate.convertAndSend("orders.events", "order.created", new OrderCreatedMessage(...))
    }
}
