package com.place2book.internal.model;

/**
 * The corrected account and contact information entered on a case
 */
public class CaseDetails {
    private Long caseId;
    private String correctRegistrationNumber;
    private String correctAccountNumber;
    private String contact;
    private String email;
    private String phone;

    public CaseDetails() {
    }

    public Long getCaseId() {
        return caseId;
    }

    public void setCaseId(Long caseId) {
        this.caseId = caseId;
    }

    public String getCorrectRegistrationNumber() {
        return correctRegistrationNumber;
    }

    public void setCorrectRegistrationNumber(String correctRegistrationNumber) {
        this.correctRegistrationNumber = correctRegistrationNumber;
    }

    public String getCorrectAccountNumber() {
        return correctAccountNumber;
    }

    public void setCorrectAccountNumber(String correctAccountNumber) {
        this.correctAccountNumber = correctAccountNumber;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
