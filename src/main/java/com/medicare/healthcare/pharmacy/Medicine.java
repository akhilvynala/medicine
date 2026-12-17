package com.medicare.healthcare.pharmacy;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "medicines",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_medicine_catalog_entry",
                columnNames = {"name", "brand", "strength", "dosage_form"}))
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String brand;

    @Column(nullable = false)
    private String strength;

    @Column(name = "dosage_form", nullable = false)
    private String dosageForm;

    protected Medicine() {
    }

    public Medicine(String name, String brand, String strength, String dosageForm) {
        this.name = name;
        this.brand = brand;
        this.strength = strength;
        this.dosageForm = dosageForm;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBrand() {
        return brand;
    }

    public String getStrength() {
        return strength;
    }

    public String getDosageForm() {
        return dosageForm;
    }
}
