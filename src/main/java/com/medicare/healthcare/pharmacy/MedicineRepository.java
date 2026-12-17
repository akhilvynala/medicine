package com.medicare.healthcare.pharmacy;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    Optional<Medicine> findFirstByNameIgnoreCaseAndBrandIgnoreCaseAndStrengthIgnoreCaseAndDosageFormIgnoreCase(
            String name, String brand, String strength, String dosageForm);
}
