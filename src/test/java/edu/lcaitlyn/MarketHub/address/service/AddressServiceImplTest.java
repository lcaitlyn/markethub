package edu.lcaitlyn.MarketHub.address.service;

import edu.lcaitlyn.MarketHub.address.dto.AddressRequest;
import edu.lcaitlyn.MarketHub.address.dto.AddressResponse;
import edu.lcaitlyn.MarketHub.address.entity.Address;
import edu.lcaitlyn.MarketHub.address.exception.AddressNotFound;
import edu.lcaitlyn.MarketHub.address.repository.AddressRepository;
import edu.lcaitlyn.MarketHub.address.utils.AddressMapper;
import edu.lcaitlyn.MarketHub.common.auth.CustomUserDetails;
import edu.lcaitlyn.MarketHub.user.entity.User;
import edu.lcaitlyn.MarketHub.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AddressServiceImplTest {

    private static final Long USER_ID = 1L;

    @Mock
    private AddressRepository addressRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomUserDetails userDetails;

    private AddressServiceImpl addressService;

    private User user;

    @BeforeEach
    void setUp() {
        addressService = new AddressServiceImpl(addressRepository, userRepository, new AddressMapper());

        user = new User();
        user.setId(USER_ID);

        when(userDetails.getId()).thenReturn(USER_ID);
        when(userRepository.getReferenceById(USER_ID)).thenReturn(user);
    }

    @Test
    void create_shouldMakeAddressDefault_whenFirstAddressAndDefaultNotRequested() {
        AddressRequest request = new AddressRequest("Russia", "Moscow", "Tverskaya 1", "125009", false);
        when(addressRepository.existsByUserAndIsDefault(user, true)).thenReturn(false);

        AddressResponse result = addressService.create(request, userDetails);

        ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);
        verify(addressRepository).save(captor.capture());
        assertThat(captor.getValue().getIsDefault()).isTrue();
        assertThat(result.isDefault()).isTrue();
    }

    @Test
    void create_shouldMakeAddressDefault_whenFirstAddressAndDefaultNotSpecified() {
        AddressRequest request = new AddressRequest("Russia", "Moscow", "Tverskaya 1", "125009", null);
        when(addressRepository.existsByUserAndIsDefault(user, true)).thenReturn(false);

        AddressResponse result = addressService.create(request, userDetails);

        assertThat(result.isDefault()).isTrue();
    }

    @Test
    void create_shouldKeepAddressNonDefault_whenDefaultAlreadyExistsAndNotRequested() {
        AddressRequest request = new AddressRequest("Russia", "Moscow", "Tverskaya 1", "125009", false);
        when(addressRepository.existsByUserAndIsDefault(user, true)).thenReturn(true);

        AddressResponse result = addressService.create(request, userDetails);

        ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);
        verify(addressRepository).save(captor.capture());
        assertThat(captor.getValue().getIsDefault()).isFalse();
        assertThat(result.isDefault()).isFalse();
    }

    @Test
    void create_shouldMakeAddressDefault_whenRequestedAndNoDefaultExists() {
        AddressRequest request = new AddressRequest("Russia", "Moscow", "Tverskaya 1", "125009", true);
        when(addressRepository.findByUserAndIsDefault(user, true)).thenReturn(Optional.empty());

        AddressResponse result = addressService.create(request, userDetails);

        ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);
        verify(addressRepository, times(1)).save(captor.capture());
        assertThat(captor.getValue().getIsDefault()).isTrue();
        assertThat(result.isDefault()).isTrue();
    }

    @Test
    void create_shouldResetOldDefault_whenNewAddressRequestedAsDefault() {
        Address oldDefault = buildAddress(5L, true, LocalDateTime.now().minusDays(2));
        AddressRequest request = new AddressRequest("Russia", "Spb", "Nevsky 2", "190000", true);
        when(addressRepository.findByUserAndIsDefault(user, true)).thenReturn(Optional.of(oldDefault));

        AddressResponse result = addressService.create(request, userDetails);

        ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);
        verify(addressRepository, times(2)).save(captor.capture());
        assertThat(captor.getAllValues().getFirst()).isSameAs(oldDefault);
        assertThat(oldDefault.getIsDefault()).isFalse();
        assertThat(captor.getAllValues().getLast().getIsDefault()).isTrue();
        assertThat(result.isDefault()).isTrue();
        assertThat(result.city()).isEqualTo("Spb");
    }

    @Test
    void create_shouldMapFieldsToResponse() {
        AddressRequest request = new AddressRequest("Russia", "Moscow", "Tverskaya 1", "125009", false);
        when(addressRepository.existsByUserAndIsDefault(user, true)).thenReturn(false);

        AddressResponse result = addressService.create(request, userDetails);

        assertThat(result.userId()).isEqualTo(USER_ID);
        assertThat(result.country()).isEqualTo("Russia");
        assertThat(result.city()).isEqualTo("Moscow");
        assertThat(result.street()).isEqualTo("Tverskaya 1");
        assertThat(result.zipCode()).isEqualTo("125009");
        assertThat(result.createdAt()).isNotNull();
    }

    @Test
    void delete_shouldThrowAddressNotFound_whenAddressDoesNotExist() {
        when(addressRepository.findByIdAndUser(99L, user)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> addressService.delete(99L, userDetails))
                .isInstanceOf(AddressNotFound.class)
                .hasMessageContaining("99");

        verify(addressRepository, never()).delete(any());
    }

    @Test
    void delete_shouldPromoteNewestAddress_whenDeletedAddressWasDefault() {
        Address deleted = buildAddress(5L, true, LocalDateTime.now().minusDays(3));
        Address newest = buildAddress(7L, false, LocalDateTime.now().minusDays(1));
        when(addressRepository.findByIdAndUser(5L, user)).thenReturn(Optional.of(deleted));
        when(addressRepository.findFirstByUserOrderByCreatedAtDesc(user)).thenReturn(Optional.of(newest));

        addressService.delete(5L, userDetails);

        verify(addressRepository).delete(deleted);
        assertThat(newest.getIsDefault()).isTrue();
        verify(addressRepository).save(newest);
    }

    @Test
    void delete_shouldKeepCurrentDefault_whenDeletedAddressWasNotDefault() {
        Address deleted = buildAddress(5L, false, LocalDateTime.now().minusDays(3));
        when(addressRepository.findByIdAndUser(5L, user)).thenReturn(Optional.of(deleted));

        addressService.delete(5L, userDetails);

        verify(addressRepository).delete(deleted);
        verify(addressRepository, never()).findFirstByUserOrderByCreatedAtDesc(any());
        verify(addressRepository, never()).save(any());
    }

    @Test
    void delete_shouldDoNothingElse_whenNoAddressesLeft() {
        Address deleted = buildAddress(5L, true, LocalDateTime.now().minusDays(3));
        when(addressRepository.findByIdAndUser(5L, user)).thenReturn(Optional.of(deleted));
        when(addressRepository.findFirstByUserOrderByCreatedAtDesc(user)).thenReturn(Optional.empty());

        addressService.delete(5L, userDetails);

        verify(addressRepository).delete(deleted);
        verify(addressRepository, never()).save(any());
    }

    private Address buildAddress(Long id, boolean isDefault, LocalDateTime createdAt) {
        Address address = new Address();
        address.setId(id);
        address.setUser(user);
        address.setCountry("Russia");
        address.setCity("Moscow");
        address.setStreet("Tverskaya 1");
        address.setZipCode("125009");
        address.setIsDefault(isDefault);
        address.setCreatedAt(createdAt);
        return address;
    }
}
