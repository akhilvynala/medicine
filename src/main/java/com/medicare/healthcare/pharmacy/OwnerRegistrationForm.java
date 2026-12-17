package com.medicare.healthcare.pharmacy;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OwnerRegistrationForm(
        @NotBlank(message = "Enter your name.") String ownerName,
        @NotBlank(message = "Enter an email address.")
                @Email(message = "Enter a valid email address.") String email,
        @NotBlank(message = "Create a password.")
                @Size(min = 8, message = "Use at least 8 characters.") String password,
        @NotBlank(message = "Confirm your password.") String confirmPassword,
        @NotBlank(message = "Enter the pharmacy name.") String pharmacyName,
        @NotBlank(message = "Enter the street address.") String addressLine,
        @NotBlank(message = "Enter the city.") String city,
        @NotBlank(message = "Enter the state or region.") String state,
        @NotBlank(message = "Enter the postal code.") String postalCode,
        String phone) {
}
