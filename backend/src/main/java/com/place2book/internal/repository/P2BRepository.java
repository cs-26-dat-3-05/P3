package com.place2book.internal.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.place2book.internal.dto.PayoutMatch;
import com.place2book.internal.model.BankAccount;
import com.place2book.internal.model.Event;
import com.place2book.internal.model.Organizer;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class P2BRepository {
    private JdbcClient jdbc;

    P2BRepository(@Qualifier("place2book") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Organizer> findOrganizerById(long id) {
        return jdbc.sql("SELECT id, name, cvr, email, phone FROM organizer WHERE id = ?")
                .param(id)
                .query(Organizer.class)
                .optional();
    }

    public List<BankAccount> findBankAccountsByOrganizerId(long organizerId) {
        return jdbc.sql(
                "SELECT id, organizer_id, accprefix, accmain, event_default, active FROM bank_account WHERE organizer_id = ?")
                .param(organizerId)
                .query(BankAccount.class)
                .list();
    }

    public List<Event> findEventsByOrganizerId(long organizerId) {
        return jdbc.sql(
                "SELECT id, bank_account_id, name, organizer_id, amount FROM event WHERE organizer_id = ?")
                .param(organizerId)
                .query(Event.class)
                .list();
    }

    public Optional<Organizer> findOrganizerFromBankStatement(long accountPrefix, long accountMain, BigDecimal amount) {
        return jdbc.sql(
                """
                        SELECT o.id, o.name, o.cvr, o.email, o.phone
                        FROM organizer o
                        JOIN bank_account b ON b.organizer_id = o.id
                        JOIN event e ON e.organizer_id = o.id
                        WHERE b.accprefix = :accprefix
                        AND b.accmain = :accmain
                        AND e.amount = :amount
                        """).param("accprefix", String.valueOf(accountPrefix))
                .param("accmain", String.valueOf(accountMain))
                .param("amount", amount)
                .query(Organizer.class)
                .optional();
        // TODO: lidt funky at konto nr er varchars i db, men long i POJO


        // Joins the event to each account thats paid and not only organizer since they can have several accounts
        // String because leading zeros in account number is kept
        // Returns a list since one account can have several payouts with equal amount so it must be set up for manual handling
                    }
        public List<PayoutMatch> findPayoutMatches(String registrationNumber, String accountNumber, BigDecimal amount){
                    return jdbc.sql("""
                SELECT event.organizer_id, event.id AS event_id
                FROM bank_account
                JOIN event ON event.bank_account_id = bank_account.id
                WHERE bank_account.accprefix = :accprefix
                  AND bank_account.accmain = :accmain
                  AND event.amount = :amount
                """)
                .param("accprefix", registrationNumber)
                .param("accmain", accountNumber)
                .param("amount", amount)
                .query(PayoutMatch.class)
                .list();
        }
    
}
