package com.liverpool.orders.user.application

import com.liverpool.orders.shared.exception.UserNotFoundException
import com.liverpool.orders.user.application.dto.CreateUserRequest
import com.liverpool.orders.user.domain.model.Address
import com.liverpool.orders.user.domain.model.User
import com.liverpool.orders.user.domain.port.GeoDataPort
import com.liverpool.orders.user.domain.port.UserRepository
import spock.lang.Specification

class UserServiceSpec extends Specification {

    UserRepository userRepository = Mock()
    GeoDataPort geoDataPort = Mock()
    UserService service = new UserService(userRepository, geoDataPort)

    def "should create user enriching address from SEPOMEX"() {
        given:
        def request = new CreateUserRequest("Juan Pérez", "juan@example.com", "Av. Insurgentes 123", "06600")
        def enrichedAddress = new Address("Av. Insurgentes 123", "06600", "Juárez", "Cuauhtémoc", "Ciudad de México")
        def savedUser = new User("user-1", "Juan Pérez", "juan@example.com", enrichedAddress)

        when:
        def result = service.create(request)

        then:
        1 * geoDataPort.enrichAddress("06600", "Av. Insurgentes 123") >> enrichedAddress
        1 * userRepository.save(_) >> savedUser
        result.id() == "user-1"
        result.fullName() == "Juan Pérez"
        result.colony() == "Juárez"
        result.municipality() == "Cuauhtémoc"
    }

    def "should return user when found by id"() {
        given:
        def address = new Address("Calle 1", "01000", "Roma", "Cuauhtémoc", "CDMX")
        def user = new User("user-1", "Ana López", "ana@example.com", address)
        userRepository.findById("user-1") >> Optional.of(user)

        when:
        def result = service.findById("user-1")

        then:
        result.id() == "user-1"
        result.email() == "ana@example.com"
    }

    def "should throw UserNotFoundException when user does not exist"() {
        given:
        userRepository.findById("nonexistent") >> Optional.empty()

        when:
        service.findById("nonexistent")

        then:
        def ex = thrown(UserNotFoundException)
        ex.message.contains("nonexistent")
    }
}
