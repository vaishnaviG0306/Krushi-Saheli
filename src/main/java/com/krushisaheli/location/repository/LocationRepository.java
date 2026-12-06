
package com.krushisaheli.location.repository;

import com.krushisaheli.location.entity.Location;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LocationRepository extends JpaRepository<Location, Long> {

    // Find locations by village
    List<Location> findByVillageContainingIgnoreCaseAndActiveTrue(
            String village
    );

    // Find locations by district
    List<Location> findByDistrictIgnoreCaseAndActiveTrue(
            String district
    );

    // Find locations by state
    List<Location> findByStateIgnoreCaseAndActiveTrue(
            String state
    );

    // Find location by PIN code
    List<Location> findByPinCodeAndActiveTrue(String pinCode);

    // Find locations by district and state
    List<Location> findByDistrictIgnoreCaseAndStateIgnoreCaseAndActiveTrue(
            String district,
            String state
    );

    // Check whether a location already exists
    boolean existsByVillageIgnoreCaseAndDistrictIgnoreCaseAndStateIgnoreCaseAndPinCode(
            String village,
            String district,
            String state,
            String pinCode
    );

    // Find a location by ID if active
    Optional<Location> findByIdAndActiveTrue(Long id);
}
