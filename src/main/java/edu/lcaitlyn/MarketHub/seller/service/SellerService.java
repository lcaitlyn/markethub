package edu.lcaitlyn.MarketHub.seller.service;

import edu.lcaitlyn.MarketHub.seller.dto.CreateSellerRequest;
import edu.lcaitlyn.MarketHub.seller.dto.SellerResponse;
import edu.lcaitlyn.MarketHub.seller.dto.UpdateSellerRequest;
import edu.lcaitlyn.MarketHub.seller.entity.Seller;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public interface SellerService {
    SellerResponse create(CreateSellerRequest dto, UserDetails userDetails);

    SellerResponse getProfile(UserDetails userDetails);

    SellerResponse updateProfile(UpdateSellerRequest dto, UserDetails userDetails);
}
