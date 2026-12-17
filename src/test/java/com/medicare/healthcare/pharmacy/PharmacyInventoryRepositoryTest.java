package com.medicare.healthcare.pharmacy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

@DataJpaTest
class PharmacyInventoryRepositoryTest {

    @Autowired
    private PharmacyRepository pharmacyRepository;

    @Autowired
    private PharmacyOwnerRepository ownerRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private PharmacyInventoryRepository inventoryRepository;

    @Test
    void searchFiltersByMedicineAndLocationExcludesOutOfStockAndSortsByPrice() {
        PharmacyOwner owner = ownerRepository.save(new PharmacyOwner("Owner", "owner@example.com", "hash"));
        PharmacyOwner otherOwner = ownerRepository.save(new PharmacyOwner("Other Owner", "other@example.com", "hash"));
        Pharmacy bostonPharmacy = pharmacyRepository.save(new Pharmacy(
                owner, "Boston Pharmacy", "10 High Street", "Boston", "MA", "02110", null));
        Pharmacy brooklinePharmacy = pharmacyRepository.save(new Pharmacy(
                otherOwner, "Brookline Pharmacy", "20 Main Street", "Brookline", "MA", "02445", null));
        Pharmacy secondBostonPharmacy = pharmacyRepository.save(new Pharmacy(
                owner, "Harbor Pharmacy", "30 State Street", "Boston", "MA", "02110", null));
        Medicine medicine = medicineRepository.save(new Medicine(
                "Paracetamol", "Generic", "500 mg", "Tablet"));

        inventoryRepository.save(new PharmacyInventory(
                bostonPharmacy, medicine, 5, new BigDecimal("4.25")));
        inventoryRepository.save(new PharmacyInventory(
                brooklinePharmacy, medicine, 0, new BigDecimal("3.00")));
        inventoryRepository.save(new PharmacyInventory(
                secondBostonPharmacy, medicine, 2, new BigDecimal("5.50")));

        var results = inventoryRepository.findAvailable(
                "paracetamol", "boston", PageRequest.of(0, 20));

        assertEquals(2, results.size());
        assertEquals("4.25", results.get(0).getPrice().toPlainString());
        assertEquals("5.50", results.get(1).getPrice().toPlainString());
        assertEquals("Boston", results.get(0).getPharmacy().getCity());
        assertEquals(2, inventoryRepository.findRecentlyUpdated("owner@example.com", PageRequest.of(0, 20)).size());
        assertEquals(1, inventoryRepository.findRecentlyUpdated("other@example.com", PageRequest.of(0, 20)).size());
    }
}
