package com.buxi.tyremart.repository;

import com.buxi.tyremart.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AddressRepository extends JpaRepository<Address, UUID> {
    List<Address> findByProfileId(UUID profileId);
}
