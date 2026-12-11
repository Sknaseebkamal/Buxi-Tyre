package com.buxi.tyremart.controller;

import com.buxi.tyremart.dto.AddressRequest;
import com.buxi.tyremart.dto.ProfileRequest;
import com.buxi.tyremart.entity.Address;
import com.buxi.tyremart.entity.Profile;
import com.buxi.tyremart.security.AuthUtils;
import com.buxi.tyremart.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public Profile profile(Authentication authentication) {
        return profileService.profile(AuthUtils.userId(authentication));
    }

    @PutMapping
    public Profile sync(Authentication authentication, @Valid @RequestBody ProfileRequest request) {
        return profileService.sync(AuthUtils.userId(authentication), request);
    }

    @GetMapping("/addresses")
    public List<Address> addresses(Authentication authentication) {
        return profileService.addresses(AuthUtils.userId(authentication));
    }

    @PostMapping("/addresses")
    public Address createAddress(Authentication authentication, @Valid @RequestBody AddressRequest request) {
        return profileService.createAddress(AuthUtils.userId(authentication), request);
    }

    @DeleteMapping("/addresses/{addressId}")
    public void deleteAddress(Authentication authentication, @PathVariable UUID addressId) {
        profileService.deleteAddress(AuthUtils.userId(authentication), addressId);
    }
}
