package com.place2book.internal.dto.DanskeBankTransactionsAPI;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * The response from Danske Bank's transaction API
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TransactionResponse(List<Transaction> transactions) {
    
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Transaction(
        String transactionId, 
        AmountDetails amountDetails, 
        Creditor creditor, 
        CreditorAccount creditorAccount,
        LocalDate bookingDate,
        TransactionAmount transactionAmount,
        String bankTransactionCode,
        List <String> remittanceInformationUnstructured,
        Links links){
        
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record AmountDetails(InstructedAmount instructedAmount){}

        public record Creditor(String name, PostalAddress postalAddress){}
        
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record CreditorAccount(String iban, String bban){}

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record TransactionAmount(String currency, BigDecimal amount){}

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Links(AspspParameters aspspParameters){}

        // href ends with the ulid of the transaction
        @JsonIgnoreProperties(ignoreUnknown = true)
        public record AspspParameters(String href){}
    }
}
