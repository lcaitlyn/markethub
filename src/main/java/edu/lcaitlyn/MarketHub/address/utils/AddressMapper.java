package edu.lcaitlyn.MarketHub.address.utils;

import edu.lcaitlyn.MarketHub.address.dto.AddressResponse;
import edu.lcaitlyn.MarketHub.address.entity.Address;
import org.springframework.stereotype.Component;

@Component
public class AddressMapper {

    public AddressResponse toDto(Address address) {
        return new AddressResponse(
                address.getId(),
                address.getUser().getId(),
                address.getCountry(),
                address.getCity(),
                address.getStreet(),
                address.getZipCode(),
                address.getIsDefault(),
                address.getCreatedAt()
        );
    }
}
