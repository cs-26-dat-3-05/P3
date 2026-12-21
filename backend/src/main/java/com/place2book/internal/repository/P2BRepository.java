package com.place2book.internal.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

import com.place2book.internal.dto.PayoutMatch;
import com.place2book.internal.model.BankAccount;
import com.place2book.internal.model.Event;
import com.place2book.internal.model.Organizer;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Reads organizers, bank accounts and events from the Place2Book mock database
 */
@Repository
public class P2BRepository {
    private JdbcClient jdbc;

    P2BRepository(@Qualifier("place2book") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Organizer> findOrganizerById(long id) {
        return jdbc.sql("SELECT id, name, cvr, contact, email, phone FROM organizer WHERE id = ?")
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

    /**
     * Finds the events a returned payout could come from: same amount, and paid out on the booking date
     * or up to 2 days before
     */
    public List<PayoutMatch> findPayoutMatches(BigDecimal amount, LocalDate bookingDate){
                return jdbc.sql("""
            SELECT e.organizer_id, e.id AS event_id,
                    b.accprefix AS acc_prefix, b.accmain AS acc_main
            FROM event e
            JOIN bank_account b ON b.id = e.bank_account_id
            WHERE e.amount = :amount
                AND e.payout_date BETWEEN :fromDate and :toDate
            """)
            .param("amount", amount)
            .param("fromDate", bookingDate.minusDays(2))
            .param("toDate", bookingDate)
            .query(PayoutMatch.class)
            .list();
    }
    
}
