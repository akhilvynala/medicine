package com.medicare.healthcare.pharmacy;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PharmacyInventoryRepository extends JpaRepository<PharmacyInventory, Long> {

    Optional<PharmacyInventory> findByPharmacyIdAndMedicineId(Long pharmacyId, Long medicineId);

    @Query("""
            select inventory from PharmacyInventory inventory
            join fetch inventory.medicine medicine
            join fetch inventory.pharmacy pharmacy
            where inventory.quantity > 0
              and (:medicineQuery is null or
                   lower(concat(medicine.name, ' ', medicine.brand, ' ', medicine.strength, ' ', medicine.dosageForm))
                       like concat('%', :medicineQuery, '%'))
              and (:locationQuery is null or
                   lower(concat(pharmacy.addressLine, ' ', pharmacy.city, ' ', pharmacy.state, ' ', pharmacy.postalCode))
                       like concat('%', :locationQuery, '%'))
            order by inventory.price asc, pharmacy.name asc
            """)
    List<PharmacyInventory> findAvailable(
            @Param("medicineQuery") String medicineQuery,
            @Param("locationQuery") String locationQuery,
            Pageable pageable);

    @Query("""
            select inventory from PharmacyInventory inventory
            join fetch inventory.medicine
            join fetch inventory.pharmacy
            where lower(inventory.pharmacy.owner.email) = lower(:ownerEmail)
            order by inventory.updatedAt desc
            """)
    List<PharmacyInventory> findRecentlyUpdated(
            @Param("ownerEmail") String ownerEmail,
            Pageable pageable);
}
