package com.vetclinic.model;

import java.sql.Timestamp;

/**
 * Represents a row in the 'owners' table.
 */
public class Owner {
    private int ownerId;
    private String fullName;
    private String phone;
    private String email;
    private String address;
    private Timestamp createdAt;

    public Owner() {
    }

    public Owner(String fullName, String phone, String email, String address) {
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public Owner(int ownerId, String fullName, String phone, String email, String address, Timestamp createdAt) {
        this.ownerId = ownerId;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.createdAt = createdAt;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Owner{id=" + ownerId + ", name='" + fullName + "', phone='" + phone + "', email='" + email + "'}";
    }
}
