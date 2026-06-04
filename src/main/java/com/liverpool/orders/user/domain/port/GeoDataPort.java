package com.liverpool.orders.user.domain.port;

import com.liverpool.orders.user.domain.model.Address;

public interface GeoDataPort {
    Address enrichAddress(String postalCode, String street);
}
