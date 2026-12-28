package com.vetclinic.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

/**
 * Represents a row in the 'treatments' table.
 */
public class Treatment {
    private int treatmentId;
    private int petId;
    private Date treatmentDate;
    private String vetName;
    private String diagnosis;
    private String treatmentDescription;
    private String medication;
    private BigDecimal cost;
    private Date followUpDate;
    private String status;
    private Timestamp createdAt;

    // Optional joined display fields from patients_pets and owners tables
    private String petName;
    private String ownerName;

    public Treatment() {
    }

    public Treatment(int petId, Date treatmentDate, String vetName, String diagnosis,
                     String treatmentDescription, String medication, BigDecimal cost,
                     Date followUpDate, String status) {
        this.petId = petId;
        this.treatmentDate = treatmentDate;
        this.vetName = vetName;
        this.diagnosis = diagnosis;
        this.treatmentDescription = treatmentDescription;
        this.medication = medication;
        this.cost = cost;
        this.followUpDate = followUpDate;
        this.status = status;
    }

    public int getTreatmentId() {
        return treatmentId;
    }

    public void setTreatmentId(int treatmentId) {
        this.treatmentId = treatmentId;
    }

    public int getPetId() {
        return petId;
    }

    public void setPetId(int petId) {
        this.petId = petId;
    }

    public Date getTreatmentDate() {
        return treatmentDate;
    }

    public void setTreatmentDate(Date treatmentDate) {
        this.treatmentDate = treatmentDate;
    }

    public String getVetName() {
        return vetName;
    }

    public void setVetName(String vetName) {
        this.vetName = vetName;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getTreatmentDescription() {
        return treatmentDescription;
    }

    public void setTreatmentDescription(String treatmentDescription) {
        this.treatmentDescription = treatmentDescription;
    }

    public String getMedication() {
        return medication;
    }

    public void setMedication(String medication) {
        this.medication = medication;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public Date getFollowUpDate() {
        return followUpDate;
    }

    public void setFollowUpDate(Date followUpDate) {
        this.followUpDate = followUpDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getPetName() {
        return petName;
    }

    public void setPetName(String petName) {
        this.petName = petName;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    @Override
    public String toString() {
        return "Treatment{id=" + treatmentId + ", petId=" + petId + ", diagnosis='" + diagnosis
                + "', status='" + status + "', cost=" + cost + "}";
    }
}
