package com.buxi.tyremart.service;

import com.buxi.tyremart.dto.AddressRequest;
import com.buxi.tyremart.dto.ProfileRequest;
import com.buxi.tyremart.entity.Address;
import com.buxi.tyremart.entity.Profile;
import com.buxi.tyremart.entity.ProfileRole;
import com.buxi.tyremart.repository.AddressRepository;
import com.buxi.tyremart.repository.ProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ProfileService {
    private final ProfileRepository profileRepository;
    private final AddressRepository addressRepository;

    public ProfileService(ProfileRepository profileRepository, AddressRepository addressRepository) {
        this.profileRepository = profileRepository;
        this.addressRepository = addressRepository;
    }

    public Profile profile(UUID id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Profile not found"));
    }

    @Transactional
    public Profile sync(UUID id, ProfileRequest request) {
        Profile profile = profileRepository.findById(id).orElseGet(() -> {
            Profile created = new Profile();
            created.setId(id);
            created.setRole(ProfileRole.CUSTOMER);
            created.setCreatedAt(OffsetDateTime.now());
            return created;
        });
        profile.setFullName(request.fullName());
        profile.setPhone(request.phone());
        profile.setUpdatedAt(OffsetDateTime.now());
        return profileRepository.save(profile);
    }

    public List<Address> addresses(UUID profileId) {
        return addressRepository.findByProfileId(profileId);
    }

    @Transactional
    public Address createAddress(UUID profileId, AddressRequest request) {
        Address address = new Address();
        address.setId(UUID.randomUUID());
        address.setProfileId(profileId);
        applyAddress(address, request);
        address.setCreatedAt(OffsetDateTime.now());
        return addressRepository.save(address);
    }

    @Transactional
    public void deleteAddress(UUID profileId, UUID addressId) {
        Address address = addressRepository.findById(addressId)
                .filter(value -> value.getProfileId().equals(profileId))
                .orElseThrow(() -> new IllegalArgumentException("Address not found"));
        addressRepository.delete(address);
    }

    private void applyAddress(Address address, AddressRequest request) {
        address.setLabel(request.label() == null || request.label().isBlank() ? "Home" : request.label());
        address.setRecipientName(request.recipientName());
        address.setPhone(request.phone());
        address.setLine1(request.line1());
        address.setLine2(request.line2());
        address.setCity(request.city());
        address.setState(request.state());
        address.setPostalCode(request.postalCode());
        address.setCountry(request.country() == null || request.country().isBlank() ? "India" : request.country());
        address.setDefault(request.isDefault());
    }
}
