package com.medicare.healthcare.pharmacy;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record StockForm(
        @NotNull(message = "Choose a pharmacy.") Long pharmacyId,
        @NotBlank(message = "Enter the medicine or tablet name.") String medicineName,
        String brand,
        @NotBlank(message = "Enter the strength, for example 500 mg.") String strength,
        @NotBlank(message = "Enter a form, for example tablet or capsule.") String dosageForm,
        @Min(value = 0, message = "Quantity cannot be negative.") int quantity,
        @NotNull(message = "Enter the price.") @DecimalMin(value = "0.0", message = "Price cannot be negative.")
                BigDecimal price) {
}
