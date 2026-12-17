package com.medicare.healthcare.pharmacy;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:owner-flow;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@Transactional
class OwnerRegistrationFlowTest {

    @Autowired
    private org.springframework.test.web.servlet.MockMvc mockMvc;

    @Autowired
    private PharmacyOwnerRepository ownerRepository;

    @Autowired
    private PharmacyRepository pharmacyRepository;

    @Autowired
    private PharmacyInventoryRepository inventoryRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void ownerCanRegisterSignInAndEnterMedicineForTheirPharmacy() throws Exception {
        String email = "owner@example.com";
        String password = "secure-test-password";

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No medicine listings yet")));

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("owner-registration"));

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("ownerName", "Sam Owner")
                        .param("email", email)
                        .param("password", password)
                        .param("confirmPassword", password)
                        .param("pharmacyName", "Corner Pharmacy")
                        .param("addressLine", "12 Main Road")
                        .param("city", "Bengaluru")
                        .param("state", "Karnataka")
                        .param("postalCode", "560001")
                        .param("phone", "08012345678"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        PharmacyOwner owner = ownerRepository.findByEmailIgnoreCase(email).orElseThrow();
        assertNotEquals(password, owner.getPasswordHash());
        assertTrue(passwordEncoder.matches(password, owner.getPasswordHash()));
        Pharmacy pharmacy = pharmacyRepository.findAllByOwnerEmailIgnoreCaseOrderByNameAsc(email).getFirst();
        assertEquals(email, pharmacy.getOwner().getEmail());

        MvcResult login = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", email)
                        .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);

        mockMvc.perform(get("/manage").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("manage"));

        mockMvc.perform(post("/manage/stock")
                        .session(session)
                        .with(csrf())
                        .param("pharmacyId", pharmacy.getId().toString())
                        .param("medicineName", "Paracetamol")
                        .param("brand", "Generic")
                        .param("strength", "500 mg")
                        .param("dosageForm", "Tablet")
                        .param("quantity", "12")
                        .param("price", "45.50"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/manage"));

        assertEquals(1, inventoryRepository.count());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Paracetamol")))
                .andExpect(content().string(containsString("Corner Pharmacy")));

        mockMvc.perform(get("/").param("medicine", "paracetamol").param("location", "bengaluru"))
                .andExpect(status().isOk())
                .andExpect(view().name("pharmacy-search"));
    }
}
