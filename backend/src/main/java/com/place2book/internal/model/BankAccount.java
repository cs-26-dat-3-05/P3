package com.place2book.internal.model;

/**
 * A bank account an organizer has in Place2Book
 */
public class BankAccount {

    private Long id;
    private Long organizerId;
    private String accPrefix; // registration number (reg. nr.)
    private String accMain; // account number (kontonr.)
    private boolean eventDefault; // used for new events
    private boolean active;

    public BankAccount(Long id, Long organizerId, String accPrefix, String accMain, boolean eventDefault,
            boolean active) {
        this.id = id;
        this.organizerId = organizerId;
        this.accPrefix = accPrefix;
        this.accMain = accMain;
        this.eventDefault = eventDefault;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrganizerId() {
        return organizerId;
    }

    public void setOrganizerId(Long organizerId) {
        this.organizerId = organizerId;
    }

    public String getAccPrefix() {
        return accPrefix;
    }

    public void setAccPrefix(String accPrefix) {
        this.accPrefix = accPrefix;
    }

    public String getAccMain() {
        return accMain;
    }

    public void setAccMain(String accMain) {
        this.accMain = accMain;
    }

    public boolean isEventDefault() {
        return eventDefault;
    }

    public void setEventDefault(boolean eventDefault) {
        this.eventDefault = eventDefault;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}