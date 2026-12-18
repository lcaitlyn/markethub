package edu.lcaitlyn.MarketHub.address.service;

import edu.lcaitlyn.MarketHub.address.exception.AddressNotFound;
import edu.lcaitlyn.MarketHub.address.dto.AddressRequest;
import edu.lcaitlyn.MarketHub.address.dto.AddressResponse;
import edu.lcaitlyn.MarketHub.address.entity.Address;
import edu.lcaitlyn.MarketHub.address.repository.AddressRepository;
import edu.lcaitlyn.MarketHub.address.utils.AddressMapper;
import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.user.entity.User;
import edu.lcaitlyn.MarketHub.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@AllArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;

    private final UserRepository userRepository;

    private final AddressMapper addressMapper;

    @Override
    public Page<AddressResponse> getAddresses(Pageable pageable, CustomUserDetails userDetails) {
        User user = userRepository.getReferenceById(userDetails.getId());

        return addressRepository
                .findAllByUser(user, pageable)
                .map(addressMapper::toDto);
    }

    @Transactional
    @Override
    public AddressResponse create(AddressRequest dto, CustomUserDetails userDetails) {
        User user = userRepository.getReferenceById(userDetails.getId());

        Address address = new Address();
        address.setUser(user);
        address.setCountry(dto.country());
        address.setCity(dto.city());
        address.setStreet(dto.street());
        address.setZipCode(dto.zipCode());
        address.setCreatedAt(LocalDateTime.now());

        if (Boolean.TRUE.equals(dto.isDefault())) {
            address.setIsDefault(true);
            addressRepository
                    .findByUserAndIsDefault(user, true)
                    .ifPresent(oldDefault -> {
                        oldDefault.setIsDefault(false);
                        addressRepository.save(oldDefault);
                    });
        } else {
            address.setIsDefault(!addressRepository.existsByUserAndIsDefault(user, true));
        }

        addressRepository.save(address);

        return addressMapper.toDto(address);
    }

    @Override
    public AddressResponse getAddress(Long addressId, CustomUserDetails userDetails) {
        User user = userRepository.getReferenceById(userDetails.getId());

        Address address = addressRepository
                .findByIdAndUser(addressId, user)
                .orElseThrow(() -> new AddressNotFound(addressId));

        return addressMapper.toDto(address);
    }

    @Transactional
    @Override
    public void delete(Long addressId, CustomUserDetails userDetails) {
        User user = userRepository.getReferenceById(userDetails.getId());

        Address address = addressRepository
                .findByIdAndUser(addressId, user)
                .orElseThrow(() -> new AddressNotFound(addressId));

        addressRepository.delete(address);

        if (address.getIsDefault()) {
            addressRepository
                    .findFirstByUserOrderByCreatedAtDesc(user)
                    .ifPresent(newDefault -> {
                        newDefault.setIsDefault(true);
                        addressRepository.save(newDefault);
                    });
        }
    }
}
