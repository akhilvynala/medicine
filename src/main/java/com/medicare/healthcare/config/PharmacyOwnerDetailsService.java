package com.medicare.healthcare.config;

import com.medicare.healthcare.pharmacy.PharmacyOwner;
import com.medicare.healthcare.pharmacy.PharmacyOwnerRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class PharmacyOwnerDetailsService implements UserDetailsService {

    private final PharmacyOwnerRepository ownerRepository;

    public PharmacyOwnerDetailsService(PharmacyOwnerRepository ownerRepository) {
        this.ownerRepository = ownerRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        PharmacyOwner owner = ownerRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("No pharmacy owner is registered with that email."));
        return User.withUsername(owner.getEmail())
                .password(owner.getPasswordHash())
                .roles("PHARMACY_OWNER")
                .build();
    }
}
