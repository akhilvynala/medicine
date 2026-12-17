package com.medicare.healthcare.pharmacy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class PharmacyServiceTest {

    @Mock
    private PharmacyRepository pharmacyRepository;

    @Mock
    private MedicineRepository medicineRepository;

    @Mock
    private PharmacyInventoryRepository inventoryRepository;

    @InjectMocks
    private PharmacyService pharmacyService;

    @Test
    void searchesNormalizedMedicineAndLocationAndBuildsDirections() {
        Pharmacy pharmacy = new Pharmacy(
                new PharmacyOwner("Owner", "owner@example.com", "hash"),
                "Central Pharmacy", "10 High St", "Boston", "MA", "02110", "555-0100");
        Medicine medicine = new Medicine("Paracetamol", "Generic", "500 mg", "Tablet");
        PharmacyInventory inventory = new PharmacyInventory(pharmacy, medicine, 8, new BigDecimal("4.25"));
        inventory.updateTimestamp();
        when(inventoryRepository.findAvailable("paracetamol", "02110", PageRequest.of(0, 100)))
                .thenReturn(List.of(inventory));

        List<MedicineAvailability> results = pharmacyService.search("  PARACETAMOL ", " 02110 ");

        verify(inventoryRepository).findAvailable("paracetamol", "02110", PageRequest.of(0, 100));
        assertEquals(1, results.size());
        assertEquals("Central Pharmacy", results.get(0).pharmacyName());
        assertEquals(new BigDecimal("4.25"), results.get(0).price());
        assertEquals(8, results.get(0).quantity());
        assertTrue(results.get(0).mapUrl().contains("High+St"));
        assertTrue(results.get(0).mapUrl().contains("02110"));
    }

    @Test
    void ownerCannotUpdateAnotherOwnersPharmacy() {
        StockForm form = new StockForm(45L, "Paracetamol", "", "500 mg", "Tablet", 3, new BigDecimal("4.25"));
        when(pharmacyRepository.findByIdAndOwnerEmailIgnoreCase(45L, "other@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> pharmacyService.updateStock("other@example.com", form));

        verify(medicineRepository, never())
                .findFirstByNameIgnoreCaseAndBrandIgnoreCaseAndStrengthIgnoreCaseAndDosageFormIgnoreCase(
                        org.mockito.ArgumentMatchers.anyString(),
                        org.mockito.ArgumentMatchers.anyString(),
                        org.mockito.ArgumentMatchers.anyString(),
                        org.mockito.ArgumentMatchers.anyString());
        verify(inventoryRepository, never()).save(org.mockito.ArgumentMatchers.any(PharmacyInventory.class));
    }
}
