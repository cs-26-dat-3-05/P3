package com.place2book.internal.model;

/**
 * An organizer from Place2Book
 */
public class Organizer {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String cvr;
    private String contact;
    private String accMain; // account number (kontonr.)
    private String accPrefix; // registration number (reg. nr.)

    public Organizer() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public String getCvr() {
        return cvr;
    }

    public void setCvr(String cvr) {
        this.cvr = cvr;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getAccMain() {
        return accMain;
    }

    public void setAccMain(String accMain) {
        this.accMain = accMain;
    }

    public String getAccPrefix() {
        return accPrefix;
    }

    public void setAccPrefix(String accPrefix) {
        this.accPrefix = accPrefix;
    }
}
