package com.openmind.customer.infrastructure.readmodel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "customer_read_models")
public class CustomerReadModel {

    @Id
    @Column(name = "id", nullable = false)
    private String id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;

    @Column(name = "email", nullable = false, length = 100)
    private String email;

    @Column(name = "address", nullable = false, length = 200)
    private String address;

    @Column(name = "billing_address", length = 200)
    private String billingAddress;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "modified_at")
    private Instant modifiedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Column(name = "action_user_id")
    private String actionUserId;

    protected CustomerReadModel() {
        // required by JPA
    }

    public CustomerReadModel(
            String id,
            String firstName,
            String lastName,
            String phoneNumber,
            String email,
            String address,
            String billingAddress,
            LocalDate dateOfBirth,
            Instant createdAt,
            String actionUserId) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
        this.billingAddress = billingAddress;
        this.dateOfBirth = dateOfBirth;
        this.createdAt = createdAt;
        this.actionUserId = actionUserId;
    }

    public void changeEmail(String email) {
        this.email = email;
    }

    public String getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public String getBillingAddress() {
        return billingAddress;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getModifiedAt() {
        return modifiedAt;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public String getActionUserId() {
        return actionUserId;
    }
}
