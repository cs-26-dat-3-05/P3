package com.place2book.internal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.place2book.internal.dto.BankTransactionDto;
import com.place2book.internal.dto.PayoutMatch;
import com.place2book.internal.model.Case;
import com.place2book.internal.model.CaseStatus;
import com.place2book.internal.model.Organizer;
import com.place2book.internal.repository.BankStatementRepository;
import com.place2book.internal.repository.P2BRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BankStatementServiceTest {

    @Mock
    BankStatementRepository bankStatementRepository;

    @Mock
    P2BRepository p2bRepository;

    @Mock
    CaseService caseService;

    BankStatementService service;

    @BeforeEach
    void setUp() {
        service = new BankStatementService(bankStatementRepository, p2bRepository, caseService);
    }

    // Test that no bankstatement is inserted when no transactions are in the fetch
    @Test
    void emptyListCreatesNoBankStatement(){
        service.importReturnedPayouts(List.of());

        verify(bankStatementRepository, never()).insertBankStatement();
    }

    // Test that wrong bankTransaction code is skipped as we only need PMNT-RCDT-RRTN
    @Test 
    void wrongBankCodeIsSkipped(){
        service.importReturnedPayouts(List.of(dto("01M8QBQYJZNWCB609E5MKMZJJE", "PMNT-ICDT-SALA" )));

        verify(bankStatementRepository, never()).insertBankStatement();
    }

    // Test that given an existing ulid is fetched we also skip since we have a table for it
    @Test
    void existingByUlidIsSkipped(){
        when(bankStatementRepository.existsByUlid("01M8QC7EDX2NE6XRHAY8GF0V52")).thenReturn(true);

        service.importReturnedPayouts(List.of(dto("01M8QC7EDX2NE6XRHAY8GF0V52", "PMNT-RCDT-RRTN")));

        verify(bankStatementRepository, never()).insertBankStatement();
    }

    // Test that a valid row creates everything: Bank Statement, Transaction and a case
    @Test
    void validRowCreatesAll(){
        when(bankStatementRepository.insertBankStatement()).thenReturn(3L);
        when(bankStatementRepository.insertTransaction(any())).thenReturn(10L);
    
        service.importReturnedPayouts(List.of(dto("01M8QHYG12K560QJS15RN1M0YV", "PMNT-RCDT-RRTN")));

        verify(bankStatementRepository).insertBankStatement();
        verify(bankStatementRepository).insertTransaction(any());
        verify(caseService).create(any(),any());
    }

    // A return with one matching payout gets organizer and event id and ORGANIZER_IDENTIFIED
    // Furthermore we check with a case created that it doesnt need manual handling
    // We set up a mock returning one match and check whats created in the new case
    @Test
    void oneMatchSetsOrganizerAndStatusChanges(){
        when(bankStatementRepository.insertBankStatement()).thenReturn(3L);
        when(bankStatementRepository.insertTransaction(any())).thenReturn(10L);
        when(p2bRepository.findPayoutMatches(new BigDecimal("155.00"),LocalDate.of(2026,12,1)))
            .thenReturn(List.of(new PayoutMatch(2,7, "5301", "0000123456")));
        Case saved = new Case();
        saved.setId(1L);
        when(caseService.create(any(), any())).thenReturn(saved);
        
        Optional<Organizer> o = Optional.of(new Organizer());
        o.get().setId(2L);
        when(p2bRepository.findOrganizerById(2)).thenReturn(o);
        when(bankStatementRepository.organizerExistsById("2")).thenReturn(false);
        service.importReturnedPayouts(List.of(dto("01M9XH4HPC30MSGF97Y0JBF9PV", "PMNT-RCDT-RRTN")));
        
        // Catches case creared in service with captor

        ArgumentCaptor<Case> captor = ArgumentCaptor.forClass(Case.class);
        verify(caseService).create(captor.capture(), eq("system"));
        assertThat(captor.getValue().getOrganizerId()).isEqualTo("2");
        assertThat(captor.getValue().getEventId()).isEqualTo("7");
        // The rejected account is the one linked to the event
        assertThat(captor.getValue().getRejectedRegistrationNumber()).isEqualTo("5301");
        assertThat(captor.getValue().getRejectedAccountNumber()).isEqualTo("0000123456");
        assertThat(captor.getValue().getRequiresAction()).isFalse();

        verify(caseService).changeStatus(1L,CaseStatus.ORGANIZER_IDENTIFIED, "system");
    }

    // Other test we do the opposite and dont return from place2book mock, but the others so we get zero matches. 
    // We do this to check for cases with no match, which require manual handling, organizer id = null, no status change
    @Test
    void noMatchRequiresAction(){
        when(bankStatementRepository.insertBankStatement()).thenReturn(3L);
        when(bankStatementRepository.insertTransaction(any())).thenReturn(  10L);

        service.importReturnedPayouts(List.of(dto("01M9XKG5E3ZSNSZRD5TT0E2C2V", "PMNT-RCDT-RRTN")));

        ArgumentCaptor<Case> captor = ArgumentCaptor.forClass(Case.class);
        verify(caseService).create(captor.capture(), eq("system"));
        assertThat(captor.getValue().getOrganizerId()).isNull();
        assertThat(captor.getValue().getRequiresAction()).isTrue();
        
        verify(caseService, never()).changeStatus(anyLong(), any(), any());
    }

    // Dto helper
    static BankTransactionDto dto(String ulid, String code) {
        return new BankTransactionDto(
            ulid,
            LocalDate.of(2026, 12, 1),
            new BigDecimal("155.00"),
            "DKK",
            "Retur af test udbetaling",
            code
            );
    }
}
