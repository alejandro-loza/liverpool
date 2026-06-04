package com.liverpool.orders.user.infrastructure.persistence;

import com.liverpool.orders.user.domain.model.Address;
import com.liverpool.orders.user.domain.model.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class UserDocument {

    @Id
    private String id;
    private String fullName;

    @Indexed(unique = true)
    private String email;

    private String street;
    private String postalCode;
    private String colony;
    private String municipality;
    private String state;

    public User toDomain() {
        return new User(id, fullName, email,
                new Address(street, postalCode, colony, municipality, state));
    }

    public static UserDocument fromDomain(User user) {
        return new UserDocument(
                user.id(),
                user.fullName(),
                user.email(),
                user.address().street(),
                user.address().postalCode(),
                user.address().colony(),
                user.address().municipality(),
                user.address().state()
        );
    }
}
