package com.liverpool.orders.order.application

import com.liverpool.orders.notification.domain.NotificationPort
import com.liverpool.orders.order.application.dto.CreateOrderRequest
import com.liverpool.orders.order.application.dto.OrderItemRequest
import com.liverpool.orders.order.domain.model.Order
import com.liverpool.orders.order.domain.model.OrderItem
import com.liverpool.orders.order.domain.model.OrderStatus
import com.liverpool.orders.order.domain.port.OrderRepository
import com.liverpool.orders.shared.exception.OrderNotFoundException
import com.liverpool.orders.shared.exception.UserNotFoundException
import com.liverpool.orders.user.domain.model.Address
import com.liverpool.orders.user.domain.model.User
import com.liverpool.orders.user.domain.port.UserRepository
import spock.lang.Specification

import java.time.LocalDateTime

class OrderServiceSpec extends Specification {

    OrderRepository orderRepository = Mock()
    UserRepository userRepository = Mock()
    NotificationPort notificationPort = Mock()
    OrderService service = new OrderService(orderRepository, userRepository, notificationPort)

    def address = new Address("Calle 1", "06600", "Juárez", "Cuauhtémoc", "CDMX")
    def user = new User("user-1", "Juan Pérez", "juan@example.com", address)

    def "should create order, calculate total and trigger notification"() {
        given:
        def items = [new OrderItemRequest("P001", "iPhone 15", 2, new BigDecimal("999.99"))]
        def request = new CreateOrderRequest("user-1", items)
        def expectedTotal = new BigDecimal("1999.98")

        userRepository.findById("user-1") >> Optional.of(user)
        orderRepository.save(_) >> { Order o ->
            new Order("order-1", o.userId(), o.userName(), o.userEmail(),
                    o.items(), o.totalAmount(), LocalDateTime.now(), OrderStatus.PENDING)
        }

        when:
        def result = service.create(request)

        then:
        result.id() == "order-1"
        result.userName() == "Juan Pérez"
        result.totalAmount() == expectedTotal
        1 * notificationPort.notifyOrderCreated("order-1", "juan@example.com", expectedTotal)
    }

    def "should throw UserNotFoundException when user does not exist"() {
        given:
        userRepository.findById("bad-user") >> Optional.empty()
        def request = new CreateOrderRequest("bad-user", [new OrderItemRequest("P001", "TV", 1, new BigDecimal("500"))])

        when:
        service.create(request)

        then:
        thrown(UserNotFoundException)
        0 * orderRepository.save(_)
        0 * notificationPort._
    }

    def "should return order summary when found"() {
        given:
        def order = new Order("order-1", "user-1", "Juan Pérez", "juan@example.com",
                [new OrderItem("P001", "iPhone 15", 1, new BigDecimal("999.99"))],
                new BigDecimal("999.99"), LocalDateTime.now(), OrderStatus.PENDING)
        orderRepository.findById("order-1") >> Optional.of(order)

        when:
        def result = service.findById("order-1")

        then:
        result.id() == "order-1"
        result.totalAmount() == new BigDecimal("999.99")
    }

    def "should throw OrderNotFoundException when order does not exist"() {
        given:
        orderRepository.findById("nonexistent") >> Optional.empty()

        when:
        service.findById("nonexistent")

        then:
        def ex = thrown(OrderNotFoundException)
        ex.message.contains("nonexistent")
    }
}
