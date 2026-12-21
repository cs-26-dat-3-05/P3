package com.place2book.internal.service;

import java.util.ArrayList;
import java.util.List;
import com.place2book.internal.dto.BankTransactionDto;
import com.place2book.internal.dto.PayoutMatch;
import com.place2book.internal.dto.OrganizerDto.BankAccountDto;
import com.place2book.internal.model.Transaction;

import com.place2book.internal.repository.BankStatementRepository;
import com.place2book.internal.repository.P2BRepository;
import com.place2book.internal.model.Case;
import com.place2book.internal.model.CaseStatus;
import com.place2book.internal.model.Organizer;

import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class BankStatementService{
    private final BankStatementRepository bankStatementRepository;
    private final P2BRepository p2bRepository;
    private final CaseService caseService;
    
    private static final Logger log = LoggerFactory.getLogger(BankStatementService.class);

    public BankStatementService(BankStatementRepository bank, P2BRepository p2b, CaseService caseS){
        this.bankStatementRepository = bank;
        this.p2bRepository = p2b;
        this.caseService = caseS;
    }
    
    private List<BankTransactionDto> filterTransactions(List<BankTransactionDto> transactions) {
        List<BankTransactionDto> filtered = new ArrayList<>();
        for (BankTransactionDto tx : transactions) {
            if (!(tx.bankTransactionCode().equals("PMNT-RCDT-RRTN"))) {
                continue;
            }
            if (bankStatementRepository.existsByUlid(tx.ulid())) {
                continue;
            }
            filtered.add(tx);
        }
        return filtered;
    }
    
    private void importTransaction(BankTransactionDto tx, Long statementId) {
        Long txId = bankStatementRepository.insertTransaction(transaction(tx, statementId));
        
        List<PayoutMatch> matches = p2bRepository.findPayoutMatches(tx.amount(), tx.bookingDate());
        
        Case newCase = new Case();
        newCase.setTransactionId(txId);
        newCase.setAmount(tx.amount());
        
        // we found the organizer if there's only a single match
        boolean organizerIdentified = matches.size() == 1 ? true : false;
        if (organizerIdentified) {
            PayoutMatch match = matches.getFirst();
            Long organizerId = match.organizerId();
            Long eventId = match.eventId();
            ensureOrganizerExists(organizerId, match);
            
            newCase.setEventId(String.valueOf(eventId));
            newCase.setOrganizerId(String.valueOf(organizerId));
            // the event's own account, as an organizer can have several
            buildCase(newCase, String.valueOf(organizerId), String.valueOf(eventId), match.accPrefix(), match.accMain());
        } else {
            newCase.setRequiresAction(true);
        }
        Case created = caseService.create(newCase, "system");
        if (organizerIdentified) {
            caseService.changeStatus(created.getId(), CaseStatus.ORGANIZER_IDENTIFIED, "system");
        }
    }
    
    /*
     * Adds organizer to Spring database, if it doesn't exist already
    */
    private void ensureOrganizerExists(Long id, PayoutMatch match) {
        if (bankStatementRepository.organizerExistsById(String.valueOf(id))) { return; }
        Organizer o = p2bRepository.findOrganizerById(id).get();
        o.setAccPrefix(match.accPrefix());
        o.setAccMain(match.accMain());
        bankStatementRepository.insert(o);
    }
    
    private void buildCase(Case c, String organizerId, String eventId, String regNo, String accNo) {
        c.setOrganizerId(organizerId);
        c.setEventId(eventId);
        c.setRejectedRegistrationNumber(regNo);
        c.setRejectedAccountNumber(accNo);
    }
    
    @Transactional
    public void importReturnedPayouts(List<BankTransactionDto> transactions) {
        List<BankTransactionDto> filtered = filterTransactions(transactions);
        
        if (filtered.isEmpty()){
            return;
        }
        long statementId = bankStatementRepository.insertBankStatement();
        
        for (BankTransactionDto tx : filtered) {
            importTransaction(tx, statementId);
            
        }
    }

    // Helper for setting all transaction values in the record
    private Transaction transaction(BankTransactionDto dto, long statementId){

        Transaction tx = new Transaction();
        tx.setBankStatementId(statementId);
        tx.setUlid(dto.ulid());
        tx.setBookingDate(dto.bookingDate());
        tx.setAmount(dto.amount());
        tx.setCurrency(dto.currency());
        tx.setRemittanceText(dto.remittanceText());

        return tx;

    }
}
