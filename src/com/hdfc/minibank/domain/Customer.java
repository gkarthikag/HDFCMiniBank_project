package com.hdfc.minibank.domain;

import java.time.LocalDate;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Customer entity (Plain Old Java Object - POJO).
 *
 * Concepts demonstrated:
 * - Encapsulation: private fields + getters.
 * - Immutability of identity: id is final and part of equals/hashCode.
 * - Validation with Regex: email and phone patterns.
 * - Date/Time API: LocalDate for DOB.
 */
public class Customer {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[6-9]\\d{9}$");

    private final String id;         // business identity (e.g., C0001)
    private String name;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;

    public Customer(String id, String name, String email, String phone, LocalDate dateOfBirth) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Customer id is required");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required");
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) throw new IllegalArgumentException("Invalid email");
        if (phone == null || !PHONE_PATTERN.matcher(phone).matches()) throw new IllegalArgumentException("Invalid phone");
        if (dateOfBirth == null) throw new IllegalArgumentException("DOB is required");

        this.id = id;
        this.name = name.trim();
        this.email = email.trim().toLowerCase();
        this.phone = phone.trim();
        this.dateOfBirth = dateOfBirth;
    }

    // Encapsulation: expose controlled access through getters/setters
    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required");
        this.name = name.trim();
    }
    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) throw new IllegalArgumentException("Invalid email");
        this.email = email.trim().toLowerCase();
    }
    public String getPhone() { return phone; }
    public void setPhone(String phone) {
        if (phone == null || !PHONE_PATTERN.matcher(phone).matches()) throw new IllegalArgumentException("Invalid phone");
        this.phone = phone.trim();
    }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) {
        if (dateOfBirth == null) throw new IllegalArgumentException("DOB is required");
        this.dateOfBirth = dateOfBirth;
    }

    // equals/hashCode: use immutable business key 'id'
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer)) return false;
        Customer that = (Customer) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Customer{" +
                "id='" + id + " " +
                ", name='" + name + " " +
                ", email='" + email + " " +
                ", phone='" + phone + " " +
                ", dateOfBirth=" + dateOfBirth +
                '}';
    }
}
