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

@Component 
public class BankStatementJob {
    Logger logger = LoggerFactory.getLogger(BankStatementJob.class);

    private final DanskeBankClient apiInitiator;
    private final BankStatementService bankStatementService;
    
    public BankStatementJob(DanskeBankClient apiInitiator, BankStatementService bankStatementService){
        this.apiInitiator = apiInitiator;
        this.bankStatementService = bankStatementService;
    }
    
    /**
     * Fetches returned transactions from the bank and imports them. Runs again
     * {@code danske-bank.poll-interval} milliseconds after the previous run finished.
     */
    @Scheduled(fixedDelayString =  "${danske-bank.poll-interval}")
    public void ScheduledBankStatement(){
        try{
            TransactionResponse response = this.apiInitiator.returnedTransactions();
            logger.debug(response.toString());

            List<BankTransactionDto> dtos = new ArrayList<>();
            for (TransactionResponse.Transaction t : response.transactions()){
                try{
                dtos.add(toDto(t));
                logger.debug("Transaction to be processed: {}", dtos.getLast());
                } catch(Exception e){
                    logger.error("Skipped a bank transaction that couldnt be read " + e);
                }
            }
            bankStatementService.importReturnedPayouts(dtos);
        }
        catch(RestClientException e){
            logger.error("API Error: " + e);
        }
        catch(Exception e){
            logger.error("UnexpectedError " + e);
        }
    }


    private BankTransactionDto toDto(TransactionResponse.Transaction t){

        // We set the fields
        String href = t.links().aspspParameters().href();
        /*
        TODO:
         Guess for the format as its unverified if theres anything to the right of the ulid
         it needs a right side bound aswell. So not sure
         */
        String ulid = href.substring(Math.max(href.lastIndexOf('/'), href.lastIndexOf('=')) + 1);

        // We join together the strings of remittance text thats in an array to a single string
        String remittanceText = t.remittanceInformationUnstructured() != null
        ? String.join(" ", t.remittanceInformationUnstructured())
        : null;


        // Returning the dto where the fields that needed handling gets passed in and the others are taken directly transaction
        return new BankTransactionDto(
                ulid,
                t.bookingDate(),
                t.transactionAmount().amount(),
                t.transactionAmount().currency(),
                remittanceText,
                t.bankTransactionCode());
    }


}
