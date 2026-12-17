package com.medicare.healthcare.pharmacy;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PharmacyOwnerRepository extends JpaRepository<PharmacyOwner, Long> {

    Optional<PharmacyOwner> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
