package com.place2book.internal.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.place2book.internal.dto.BankTransactionDto;
import com.place2book.internal.repository.BankStatementRepository;
import com.place2book.internal.repository.P2BRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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

    // Test that wrong bankTransaction code is skipped as we only need PMNT-ICDT-RRTN
    @Test 
    void wrongBankCodeIsSkipped(){
        service.importReturnedPayouts(List.of(dto("01M8QBQYJZNWCB609E5MKMZJJE", "PMNT-ICDT-SALA" )));

        verify(bankStatementRepository, never()).insertBankStatement();
    }

    // Test that given an existing ulid is fetched we also skip since we have a table for it
    @Test
    void existingByUlidIsSkipped(){
        when(bankStatementRepository.existsByUlid("01M8QC7EDX2NE6XRHAY8GF0V52")).thenReturn(true);

        service.importReturnedPayouts(List.of(dto("01M8QC7EDX2NE6XRHAY8GF0V52", "PMNT-ICDT-RRTN")));

        verify(bankStatementRepository, never()).insertBankStatement();
    }

    // Test that a valid row creates everything: Bank Statement, Transaction and a case
    @Test
    void validRowCreatesAll(){
        when(bankStatementRepository.insertBankStatement()).thenReturn(3L);
        when(bankStatementRepository.insertTransaction(any())).thenReturn(10L);
    
        service.importReturnedPayouts(List.of(dto("01M8QHDESGM4CHR5MZSMR9EZG8", "PMNT-ICDT-RRTN")));

        verify(bankStatementRepository).insertBankStatement();
        verify(bankStatementRepository).insertTransaction(any());
        verify(caseService).create(any(),any());

    }
    // Dto helper
    static BankTransactionDto dto(String ulid, String code) {
    return new BankTransactionDto(
            ulid,
            LocalDate.of(2026, 12, 1),
            new BigDecimal("155.00"),
            "DKK",
            "Retur af test udbetaling",
            code,
            "8471",
            "1234567890");
}
}