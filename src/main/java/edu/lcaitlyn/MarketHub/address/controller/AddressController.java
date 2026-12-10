package edu.lcaitlyn.MarketHub.address.controller;

import edu.lcaitlyn.MarketHub.address.dto.AddressRequest;
import edu.lcaitlyn.MarketHub.address.dto.AddressResponse;
import edu.lcaitlyn.MarketHub.address.service.AddressService;
import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/address")
@AllArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping
    public Page<AddressResponse> getAddresses(
            @PageableDefault(size = 10) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return addressService.getAddresses(pageable, userDetails);
    }

    @PostMapping
    public ResponseEntity<?> create(
            @RequestBody @Valid AddressRequest addressRequest,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        AddressResponse response = addressService.create(addressRequest, userDetails);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<?> getAddress(
            @PathVariable Long addressId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        AddressResponse address = addressService.getAddress(addressId, userDetails);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(address);
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<?> delete(
            @PathVariable Long addressId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        addressService.delete(addressId, userDetails);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }
}
