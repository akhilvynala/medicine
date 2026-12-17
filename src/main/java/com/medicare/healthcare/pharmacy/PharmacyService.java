package com.medicare.healthcare.pharmacy;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PharmacyService {

    private static final int MAX_SEARCH_RESULTS = 100;
    private static final int MAX_MANAGEMENT_ROWS = 100;

    private final PharmacyRepository pharmacyRepository;
    private final MedicineRepository medicineRepository;
    private final PharmacyInventoryRepository inventoryRepository;

    public PharmacyService(
            PharmacyRepository pharmacyRepository,
            MedicineRepository medicineRepository,
            PharmacyInventoryRepository inventoryRepository) {
        this.pharmacyRepository = pharmacyRepository;
        this.medicineRepository = medicineRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional(readOnly = true)
    public List<MedicineAvailability> search(String medicine, String location) {
        List<PharmacyInventory> inventory = inventoryRepository.findAvailable(
                normalizeFilter(medicine),
                normalizeFilter(location),
                PageRequest.of(0, MAX_SEARCH_RESULTS));
        return inventory.stream().map(this::toAvailability).toList();
    }

    @Transactional(readOnly = true)
    public List<Pharmacy> getPharmacies(String ownerEmail) {
        return pharmacyRepository.findAllByOwnerEmailIgnoreCaseOrderByNameAsc(ownerEmail);
    }

    @Transactional(readOnly = true)
    public List<PharmacyInventory> getRecentInventory(String ownerEmail) {
        return inventoryRepository.findRecentlyUpdated(ownerEmail, PageRequest.of(0, MAX_MANAGEMENT_ROWS));
    }

    @Transactional(readOnly = true)
    public boolean pharmacyExistsForOwner(Long pharmacyId, String ownerEmail) {
        return pharmacyRepository.existsByIdAndOwnerEmailIgnoreCase(pharmacyId, ownerEmail);
    }

    @Transactional
    public void updateStock(String ownerEmail, StockForm form) {
        Pharmacy pharmacy = pharmacyRepository.findByIdAndOwnerEmailIgnoreCase(form.pharmacyId(), ownerEmail)
                .orElseThrow(() -> new IllegalArgumentException("The selected pharmacy no longer exists."));
        String brand = form.brand() == null || form.brand().isBlank() ? "Generic" : form.brand().trim();
        String name = form.medicineName().trim();
        String strength = form.strength().trim();
        String dosageForm = form.dosageForm().trim();
        Medicine medicine = medicineRepository
                .findFirstByNameIgnoreCaseAndBrandIgnoreCaseAndStrengthIgnoreCaseAndDosageFormIgnoreCase(
                        name, brand, strength, dosageForm)
                .orElseGet(() -> medicineRepository.save(new Medicine(name, brand, strength, dosageForm)));

        PharmacyInventory inventory = inventoryRepository
                .findByPharmacyIdAndMedicineId(pharmacy.getId(), medicine.getId())
                .orElseGet(() -> new PharmacyInventory(pharmacy, medicine, form.quantity(), form.price()));
        inventory.updateStock(form.quantity(), form.price());
        inventoryRepository.save(inventory);
    }

    private MedicineAvailability toAvailability(PharmacyInventory inventory) {
        Pharmacy pharmacy = inventory.getPharmacy();
        Medicine medicine = inventory.getMedicine();
        String address = String.join(", ",
                pharmacy.getAddressLine(),
                pharmacy.getCity(),
                pharmacy.getState(),
                pharmacy.getPostalCode());
        String mapUrl = "https://www.google.com/maps/search/?api=1&query="
                + URLEncoder.encode(address, StandardCharsets.UTF_8);
        return new MedicineAvailability(
                medicine.getName(),
                medicine.getBrand(),
                medicine.getStrength(),
                medicine.getDosageForm(),
                pharmacy.getName(),
                address,
                pharmacy.getPhone(),
                inventory.getPrice(),
                inventory.getQuantity(),
                inventory.getUpdatedAt(),
                mapUrl);
    }

    private String normalizeFilter(String value) {
        return value == null || value.isBlank() ? null : value.trim().toLowerCase(Locale.ROOT);
    }

}
