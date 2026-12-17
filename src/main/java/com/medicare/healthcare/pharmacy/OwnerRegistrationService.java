package com.medicare.healthcare.pharmacy;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OwnerRegistrationService {

    private final PharmacyOwnerRepository ownerRepository;
    private final PharmacyRepository pharmacyRepository;
    private final PasswordEncoder passwordEncoder;

    public OwnerRegistrationService(
            PharmacyOwnerRepository ownerRepository,
            PharmacyRepository pharmacyRepository,
            PasswordEncoder passwordEncoder) {
        this.ownerRepository = ownerRepository;
        this.pharmacyRepository = pharmacyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public boolean emailInUse(String email) {
        return ownerRepository.existsByEmailIgnoreCase(email.trim());
    }

    @Transactional
    public void register(OwnerRegistrationForm form) {
        String email = form.email().trim().toLowerCase(java.util.Locale.ROOT);
        PharmacyOwner owner = ownerRepository.save(new PharmacyOwner(
                form.ownerName().trim(),
                email,
                passwordEncoder.encode(form.password())));
        pharmacyRepository.save(new Pharmacy(
                owner,
                form.pharmacyName().trim(),
                form.addressLine().trim(),
                form.city().trim(),
                form.state().trim(),
                form.postalCode().trim(),
                normalizeOptional(form.phone())));
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
