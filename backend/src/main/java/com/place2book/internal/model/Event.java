package com.place2book.internal.model;

import java.math.BigDecimal;

/**
 * An event in Place2Book
 */
public class Event {

    private Long id;
    private Long bankAccountId; // the account the event is paid out to
    private Long organizerId;
    private String name;
    private BigDecimal amount; // the payout amount

    public Event(Long id, Long bankAccountId, Long organizerId, String name, BigDecimal amount) {
        this.id = id;
        this.bankAccountId = bankAccountId;
        this.organizerId = organizerId;
        this.name = name;
        this.amount = amount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBankAccountId() {
        return bankAccountId;
    }

    public void setBankAccountId(Long bankAccountId) {
        this.bankAccountId = bankAccountId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getOrganizerId() {
        return organizerId;
    }

    public void setOrganizerId(Long organizerId) {
        this.organizerId = organizerId;
    }
    
    public BigDecimal getEventAmount() {
        return amount;
    }
    
    public void setEventAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
