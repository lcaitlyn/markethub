package edu.lcaitlyn.MarketHub.seller.controller;

import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.seller.dto.CreateSellerRequest;
import edu.lcaitlyn.MarketHub.seller.dto.SellerResponse;
import edu.lcaitlyn.MarketHub.seller.dto.UpdateSellerRequest;
import edu.lcaitlyn.MarketHub.seller.service.SellerService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/api/seller")
public class SellerController {

    private final SellerService sellerService;

    @PostMapping("/create")
    public ResponseEntity<?> createSeller(
            @RequestBody @Valid CreateSellerRequest dto,
            @AuthenticationPrincipal CustomUserDetails userDetails
            ) {


        SellerResponse reponse = sellerService.create(dto, userDetails);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(reponse);
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        SellerResponse profile = sellerService.getProfile(userDetails);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(profile);
    }

    @PatchMapping("/profile")
    public ResponseEntity<?> updateProfile(
            @RequestBody @Valid UpdateSellerRequest dto,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        SellerResponse profile = sellerService.updateProfile(dto, userDetails);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(profile);
    }
}
