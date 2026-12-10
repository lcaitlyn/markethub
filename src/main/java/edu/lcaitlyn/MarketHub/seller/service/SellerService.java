package edu.lcaitlyn.MarketHub.seller.service;

import edu.lcaitlyn.MarketHub.seller.dto.CreateSellerDto;
import edu.lcaitlyn.MarketHub.seller.dto.SellerResponseDto;
import edu.lcaitlyn.MarketHub.seller.dto.UpdateSellerDto;
import edu.lcaitlyn.MarketHub.seller.entity.Seller;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public interface SellerService {
    SellerResponseDto create(CreateSellerDto dto, UserDetails userDetails);

    SellerResponseDto getProfile(UserDetails userDetails);

    SellerResponseDto updateProfile(UpdateSellerDto dto, UserDetails userDetails);
}
