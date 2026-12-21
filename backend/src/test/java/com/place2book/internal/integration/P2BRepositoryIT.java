package com.place2book.internal.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.place2book.internal.dto.PayoutMatch;
import com.place2book.internal.model.Organizer;
import com.place2book.internal.repository.P2BRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("dev") // The tests share one database with the dev-profile tests, which load the seed data
public class P2BRepositoryIT {

    private final P2BRepository p2brepo;
    
    @Autowired
    P2BRepositoryIT(P2BRepository p2brepo) {
        this.p2brepo = p2brepo;
    }
    
    @Test
    void findOrganizerById() {
        Organizer organizer = p2brepo.findOrganizerById(1).orElseThrow();
        assertThat(organizer.getName()).isEqualTo("Aalborg Jazz Festival");
    }
    
    @Test
    void returnEmptyOptionalWhenIdDoesNotExist() {
        Organizer organizer = p2brepo.findOrganizerById(-1).orElse(new Organizer());
        assertThat(organizer.getName()).isEqualTo(null);
    }

    @Test
    void oneMatchReturnsOrganizerEvent(){
        // Check for if a case with x amount and booking date yields the correct event and organizer id's
        List<PayoutMatch> matches = p2brepo.findPayoutMatches(new BigDecimal("8608.00"), LocalDate.of(2026,12,8));
        assertThat(matches).containsExactly(new PayoutMatch(1,6, "9070", "1234567890"));
    }

    @Test
    void payoutOutsideWindow(){
        // Event (ikast cirkus) is found by the amount and then its date (7 december) is compared with 10th and thus not in 2 day matching interval
        List<PayoutMatch> matches = p2brepo.findPayoutMatches(new BigDecimal("8608.00"), LocalDate.of(2026, 12, 10));
        assertThat(matches).isEmpty();
    }

    @Test
    void wrongAmountReturnsNoMatch(){
        // Is there any event with 100 as amount on 8th december?
        List<PayoutMatch> matches = p2brepo.findPayoutMatches(new BigDecimal("100.00"), LocalDate.of(2026, 12, 8));
        assertThat(matches).isEmpty();
    }

    @Test
    void twoPayoutsSameAmountAndDate(){
        // Both are returned. In backend this is what processes to manual handling. Here aab and aalborg kultur & kongres center
        List<PayoutMatch> matches = p2brepo.findPayoutMatches(new BigDecimal("1000.00"), LocalDate.of(2026, 12, 9));
        assertThat(matches).hasSize(2);
    }
}
