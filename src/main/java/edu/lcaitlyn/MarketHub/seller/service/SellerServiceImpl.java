package edu.lcaitlyn.MarketHub.seller.service;

import edu.lcaitlyn.MarketHub.seller.dto.CreateSellerDto;
import edu.lcaitlyn.MarketHub.seller.dto.SellerResponseDto;
import edu.lcaitlyn.MarketHub.seller.dto.UpdateSellerDto;
import edu.lcaitlyn.MarketHub.seller.entity.Seller;
import edu.lcaitlyn.MarketHub.seller.exceptions.UserIsNotSellerException;
import edu.lcaitlyn.MarketHub.seller.exceptions.UserIsAlreadyASellerException;
import edu.lcaitlyn.MarketHub.seller.repository.SellerRepository;
import edu.lcaitlyn.MarketHub.user.entity.User;
import edu.lcaitlyn.MarketHub.user.exceptions.UserNotFoundException;
import edu.lcaitlyn.MarketHub.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@AllArgsConstructor
public class SellerServiceImpl implements SellerService {

    private final SellerRepository sellerRepository;

    private final UserRepository userRepository;

    @Transactional
    @Override
    public SellerResponseDto create(CreateSellerDto dto, UserDetails userDetails) {
        if (sellerRepository.existsByUser_Email(userDetails.getUsername())) {
            throw new UserIsAlreadyASellerException();
        }

        User user = userRepository
                .findByEmail(userDetails.getUsername())
                .orElseThrow(UserNotFoundException::new);

        Seller seller = new Seller();
        seller.setShopName(dto.shopName());
        seller.setDescription(dto.description());
        seller.setUser(user);
        seller.setCreatedAt(LocalDateTime.now());

        seller = sellerRepository.save(seller);

        return new SellerResponseDto(
                seller.getId(),
                seller.getShopName(),
                seller.getDescription(),
                seller.getCreatedAt()
        );
    }

    @Override
    public SellerResponseDto getProfile(UserDetails userDetails) {
        Seller seller = sellerRepository
                .findByUserEmail(userDetails.getUsername())
                .orElseThrow(UserIsNotSellerException::new);

        return new SellerResponseDto(
                seller.getId(),
                seller.getShopName(),
                seller.getDescription(),
                seller.getCreatedAt()
        );
    }

    @Override
    public SellerResponseDto updateProfile(UpdateSellerDto dto, UserDetails userDetails) {
        Seller seller = sellerRepository
                .findByUserEmail(userDetails.getUsername())
                .orElseThrow(UserIsNotSellerException::new);

        seller.setShopName(dto.shopName());
        seller.setDescription(dto.description());

        seller = sellerRepository.save(seller);

        return new SellerResponseDto(
                seller.getId(),
                seller.getShopName(),
                seller.getDescription(),
                seller.getCreatedAt()
        );
    }
}
