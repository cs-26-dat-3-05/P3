package com.place2book.internal.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * A returned payout from a bank statement
 */
public class Transaction{
    private Long transactionId;
    private Long bankStatementId;
    private String ulid; // the bank's id of the transaction
    private LocalDate bookingDate;
    private BigDecimal amount;
    private String currency;
    private String remittanceText; // the message on the transfer
    private LocalDateTime createdAt;

    public Transaction(){}

    public Long getTransactionId(){
        return transactionId;
    }
    public void setTransactionId(Long transactionId){
        this.transactionId = transactionId;
    }

    public Long getBankStatementId(){
        return bankStatementId;
    }
    public void setBankStatementId(Long bankStatementId){
        this.bankStatementId = bankStatementId;
    }

    public String getUlid(){
        return ulid;
    }
    public void setUlid(String ulid){
        this.ulid = ulid;
    }

    public LocalDate getBookingDate(){
        return bookingDate;
    }
    public void setBookingDate(LocalDate bookingDate){
        this.bookingDate = bookingDate;
    }

    public BigDecimal getAmount(){
        return amount;
    }
    public void setAmount(BigDecimal amount){
        this.amount = amount;
    }

    public String getCurrency(){
        return currency;
    }
    public void setCurrency(String currency){
        this.currency = currency;
    }

    public String getRemittanceText(){
        return remittanceText;
    }
    public void setRemittanceText(String remittanceText){
        this.remittanceText = remittanceText;
    }

    public LocalDateTime getCreatedAt(){
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt){
        this.createdAt = createdAt;
    }

    
}