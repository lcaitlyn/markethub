package edu.lcaitlyn.MarketHub.address.repository;

import edu.lcaitlyn.MarketHub.address.dto.AddressResponse;
import edu.lcaitlyn.MarketHub.address.entity.Address;
import edu.lcaitlyn.MarketHub.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
    Page<Address> findAllByUser(User user, Pageable pageable);

    Optional<Address> findByUserAndIsDefault(User user, Boolean isDefault);

    boolean existsByUserAndIsDefault(User user, Boolean isDefault);

    Optional<Address> findFirstByUserOrderByCreatedAtDesc(User user);

    Optional<Address> findByIdAndUser(Long id, User user);
}
