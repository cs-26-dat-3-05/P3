package com.place2book.internal.service;

import java.util.ArrayList;
import java.util.List;
import com.place2book.internal.dto.BankTransactionDto;
import com.place2book.internal.dto.PayoutMatch;
import com.place2book.internal.model.Transaction;

import com.place2book.internal.repository.BankStatementRepository;
import com.place2book.internal.repository.P2BRepository;
import com.place2book.internal.model.BankAccount;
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
    @Transactional
    public void importReturnedPayouts(List<BankTransactionDto> transactions){
        List<BankTransactionDto> newTransactions = new ArrayList<>();
            for(int i = 0; i < transactions.size(); i++){
                BankTransactionDto tx = transactions.get(i);

                // We check if it contains right bankstatus code
                if(!"PMNT-RCDT-RRTN".equals(tx.bankTransactionCode())){
                    continue;
                }
                // We check if the transaction already exists. Just skip, no reason storing dupes
                if(bankStatementRepository.existsByUlid(tx.ulid())){
                    continue;
                }
                // Ok if none of the fail checks passed lets add it to the record
                newTransactions.add(tx);
                log.debug("Transaction does not yet exist in system, will be processed further:", tx.toString());
            }
                 // If the list of transactio we looped through, theres no bank statement to link to
                if(newTransactions.isEmpty()){
                    return;
                }
                // Else given there are new transactions in it we insert a bank statement and set the id equal to te newly inserted id in bankstatement table
                long statementId = bankStatementRepository.insertBankStatement();

                for(int i = 0; i < newTransactions.size(); i++){
                    BankTransactionDto dto = newTransactions.get(i);
                        long transactionId = bankStatementRepository.insertTransaction(transaction(dto, statementId));

                        List<PayoutMatch> matches = p2bRepository.findPayoutMatches(
                            dto.amount(), dto.bookingDate());
                        log.debug("found {} matches for case {}", matches.size(), dto.toString());
                        
                        Case newCase = new Case();
                        newCase.setTransactionId(transactionId);
                        newCase.setAmount(dto.amount());

                        boolean organizerFound = matches.size() == 1;
                        if(organizerFound){
                            PayoutMatch match = matches.get(0);
                            
                            // find invalid bank account from p2b db
                            BankAccount account = p2bRepository.findBankAccountsByOrganizerId(
                                match.organizerId()).get(0);

                            Organizer o = p2bRepository.findOrganizerById(match.organizerId()).get();
                            
                            // check wether organizer exists in db already
                            if (!bankStatementRepository.organizerExistsById(String.valueOf(match.organizerId()))) {
                                // if not, we insert
                                o.setAccPrefix(account.getAccPrefix());
                                o.setAccMain(account.getAccMain());
                                bankStatementRepository.insert(o);
                                
                                newCase.setOrganizerId(o.getId().toString());
                            } else {
                                // else set id to pre existing value
                                newCase.setOrganizerId(String.valueOf(match.organizerId()));
                            }
                            
                            newCase.setEventId(String.valueOf(match.eventId()));
                            
                            newCase.setRejectedRegistrationNumber(account.getAccPrefix());
                            newCase.setRejectedAccountNumber(account.getAccMain());
                            
                            // set updated id for case
                            newCase.setOrganizerId(String.valueOf(o.getId()));
                        } else {
                            newCase.setRequiresAction(true);
                        }

                        Case created = caseService.create(newCase, "system");

                        if(organizerFound){
                            caseService.changeStatus(created.getId(), CaseStatus.ORGANIZER_IDENTIFIED, "system");
                        }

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
