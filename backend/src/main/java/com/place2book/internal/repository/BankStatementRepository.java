package com.place2book.internal.repository;
import java.util.Optional;

import com.place2book.internal.model.Organizer;
import com.place2book.internal.model.Transaction;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class BankStatementRepository{

    private final JdbcClient jdbc;

    BankStatementRepository (JdbcClient jdbc){
        this.jdbc = jdbc;
    }

    // Method for writing the bankstatement into sql and then getting the id back.
    // Single and long just means we expect a single number from the id in bankstatement table
    public long insertBankStatement(){
        return jdbc.sql("INSERT INTO bank_statement DEFAULT VALUES RETURNING id")
        .query(Long.class)
        .single();
    }
    
    public boolean organizerExists(String name, String email){
        return jdbc.sql("""
            SELECT EXISTS (SELECT 1 FROM organizers
                           WHERE (name = :name AND email = :email))
            """)
            .param("name", name)
            .param("email", email)
            .query(Boolean.class)
                .single();
    }

    // Since ulid is not generated (UNIQUE) in v1 we make a check if the row we insert has a ulid thats already in the table transaction
    public boolean existsByUlid(String ulid){
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM transactions WHERE ulid = ?)")
            .param(ulid)
            .query(Boolean.class)
            .single();
    }
    
    public boolean organizerExistsById(String id) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM organizers WHERE id = ?)")
            .param(id)
            .query(Boolean.class)
            .single();
    }
    
    public Organizer insert(Organizer o) {
        return jdbc.sql("""
            INSERT INTO organizers (id, name, email, contact, phone, registration_number, account_number)
                 VALUES (:id, :name, :email, :contact, :phone, :registration_number, :account_number)
                 RETURNING id, name, email, contact, phone, registration_number, account_number
            """)
            .param("id", o.getId())
            .param("name", o.getName())
            .param("email", o.getEmail())
            .param("contact", o.getContact())
            .param("phone", o.getPhone())
            .param("registration_number", o.getAccPrefix())
            .param("account_number", o.getAccMain())
            .query(Organizer.class)
                 .single();
    }
        
    // Primary key stays out as its the PK
    // Now for createdAt 
    public long insertTransaction(Transaction tx){
        return jdbc.sql("""
            INSERT INTO transactions (ulid, bank_statement_id, booking_date, amount, currency, remittance_text, created_at)
            VALUES (:ulid, :bankStatementId, :bookingDate, :amount, :currency, :remittanceText, now())
            RETURNING id
        """)
        .param("ulid", tx.getUlid())
        .param("bankStatementId", tx.getBankStatementId())
        .param("bookingDate", tx.getBookingDate())
        .param("amount", tx.getAmount())
        .param("currency", tx.getCurrency())
        .param("remittanceText", tx.getRemittanceText())
        .query(Long.class)
        .single();
        
    }
}
