package com.medicare.healthcare.pharmacy;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PharmacyController {

    private final PharmacyService pharmacyService;

    public PharmacyController(PharmacyService pharmacyService) {
        this.pharmacyService = pharmacyService;
    }

    @GetMapping("/")
    public String search(
            @RequestParam(required = false) String medicine,
            @RequestParam(required = false) String location,
            Model model) {
        model.addAttribute("medicine", medicine == null ? "" : medicine);
        model.addAttribute("location", location == null ? "" : location);
        model.addAttribute("searched", medicine != null || location != null);
        model.addAttribute("results", pharmacyService.search(medicine, location));
        return "pharmacy-search";
    }

    @GetMapping("/api/pharmacies/search")
    @ResponseBody
    public List<MedicineAvailability> searchApi(
            @RequestParam(required = false) String medicine,
            @RequestParam(required = false) String location) {
        return pharmacyService.search(medicine, location);
    }

    @GetMapping("/manage")
    public String manage(Model model, Principal principal) {
        addManagementData(model, principal.getName());
        return "manage";
    }

    @PostMapping("/manage/stock")
    public String updateStock(
            @Valid @ModelAttribute("stockForm") StockForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes,
            Principal principal) {
        String ownerEmail = principal.getName();
        if (!bindingResult.hasErrors() && !pharmacyService.pharmacyExistsForOwner(form.pharmacyId(), ownerEmail)) {
            bindingResult.rejectValue("pharmacyId", "pharmacy.notFound", "Choose one of your registered pharmacies.");
        }
        if (bindingResult.hasErrors()) {
            addManagementData(model, ownerEmail);
            return "manage";
        }
        pharmacyService.updateStock(ownerEmail, form);
        redirectAttributes.addFlashAttribute("successMessage", "Medicine availability and price updated.");
        return "redirect:/manage";
    }

    private void addManagementData(Model model, String ownerEmail) {
        model.addAttribute("pharmacies", pharmacyService.getPharmacies(ownerEmail));
        model.addAttribute("inventory", pharmacyService.getRecentInventory(ownerEmail));
        if (!model.containsAttribute("stockForm")) {
            model.addAttribute("stockForm", new StockForm(null, "", "", "", "Tablet", 0, null));
        }
    }
}
