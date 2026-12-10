package edu.lcaitlyn.MarketHub.address.service;

import edu.lcaitlyn.MarketHub.address.dto.AddressRequest;
import edu.lcaitlyn.MarketHub.address.dto.AddressResponse;
import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public interface AddressService {
    AddressResponse getAddress(Long addressId, CustomUserDetails userDetails);
    Page<AddressResponse> getAddresses(Pageable pageable, CustomUserDetails userDetails);
    AddressResponse create(AddressRequest dto, CustomUserDetails userDetails);
    void delete(Long addressId, CustomUserDetails userDetails);
}
