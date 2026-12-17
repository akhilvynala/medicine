package com.medicare.healthcare.pharmacy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MedicineAvailability(
        String medicineName,
        String brand,
        String strength,
        String dosageForm,
        String pharmacyName,
        String address,
        String phone,
        BigDecimal price,
        int quantity,
        LocalDateTime updatedAt,
        String mapUrl) {
}
