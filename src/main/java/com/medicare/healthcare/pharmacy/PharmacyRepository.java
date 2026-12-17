package com.medicare.healthcare.pharmacy;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PharmacyRepository extends JpaRepository<Pharmacy, Long> {

    List<Pharmacy> findAllByOwnerEmailIgnoreCaseOrderByNameAsc(String email);

    boolean existsByIdAndOwnerEmailIgnoreCase(Long id, String email);

    Optional<Pharmacy> findByIdAndOwnerEmailIgnoreCase(Long id, String email);
}
