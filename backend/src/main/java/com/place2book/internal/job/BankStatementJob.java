package com.place2book.internal.job;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import com.place2book.internal.client.DanskeBankClient;
import com.place2book.internal.dto.DanskeBankTransactionsAPI.TransactionResponse;
import com.place2book.internal.service.BankStatementService;
import com.place2book.internal.dto.BankTransactionDto;

/**
 * Imports payouts that the bank has returned so a case can be created for each of them
 */
@Component 
public class BankStatementJob {
    private static final Logger log = LoggerFactory.getLogger(BankStatementJob.class);

    private final DanskeBankClient apiInitiator;
    private final BankStatementService bankStatementService;
    
    public BankStatementJob(DanskeBankClient apiInitiator, BankStatementService bankStatementService){
        this.apiInitiator = apiInitiator;
        this.bankStatementService = bankStatementService;
    }
    
    /**
     * Fetches the returned transactions and imports them. Runs every
     * {@code danske-bank.poll-interval} milliseconds after the previous run finished
     * Transactions that cant be read will be logged and skipped
     */
    @Scheduled(fixedDelayString =  "${danske-bank.poll-interval}")
    public void ScheduledBankStatement(){
        try{
            TransactionResponse response = this.apiInitiator.returnedTransactions();
            log.debug(response.toString());

            List<BankTransactionDto> dtos = new ArrayList<>();
            for (TransactionResponse.Transaction t : response.transactions()){
                try{
                  dtos.add(toDto(t));
                  log.debug("Transaction to be processed: {}", dtos.getLast());
                } catch(Exception e){
                    log.error("Skipped a bank transaction that couldnt be read " + e);
                }
            }
            bankStatementService.importReturnedPayouts(dtos);
        }
        catch(RestClientException e){
            log.error("API Error: " + e);
        }
        catch(Exception e){
            log.error("UnexpectedError " + e);
        }
    }


    /**
     * Maps a transaction from the banks response to the format used by the import
     */
    private BankTransactionDto toDto(TransactionResponse.Transaction t){

        // The transaction's ulid is the last part of its link
        String href = t.links().aspspParameters().href();
        // TODO: Verify the link format. If anything can follow the ulid it must be cut off too.
        String ulid = href.substring(Math.max(href.lastIndexOf('/'), href.lastIndexOf('=')) + 1);

        String remittanceText = t.remittanceInformationUnstructured() != null
        ? String.join(" ", t.remittanceInformationUnstructured())
        : null;

        return new BankTransactionDto(
                ulid,
                t.bookingDate(),
                t.transactionAmount().amount(),
                t.transactionAmount().currency(),
                remittanceText,
                t.bankTransactionCode());
    }


}
