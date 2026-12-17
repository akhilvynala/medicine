package com.medicare.healthcare.config;

import com.medicare.healthcare.pharmacy.OwnerRegistrationForm;
import com.medicare.healthcare.pharmacy.OwnerRegistrationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class OwnerRegistrationController {

    private final OwnerRegistrationService registrationService;

    public OwnerRegistrationController(OwnerRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/register")
    public String registration(Model model) {
        if (!model.containsAttribute("registrationForm")) {
            model.addAttribute("registrationForm", emptyForm());
        }
        return "owner-registration";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("registrationForm") OwnerRegistrationForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (form.password() != null
                && form.confirmPassword() != null
                && !form.password().equals(form.confirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "Passwords do not match.");
        }
        if (form.email() != null && !form.email().isBlank() && registrationService.emailInUse(form.email())) {
            bindingResult.rejectValue("email", "email.duplicate", "An account with this email already exists.");
        }
        if (bindingResult.hasErrors()) {
            return "owner-registration";
        }

        registrationService.register(form);
        redirectAttributes.addFlashAttribute("registered", true);
        return "redirect:/login";
    }

    private OwnerRegistrationForm emptyForm() {
        return new OwnerRegistrationForm("", "", "", "", "", "", "", "", "", "");
    }
}
