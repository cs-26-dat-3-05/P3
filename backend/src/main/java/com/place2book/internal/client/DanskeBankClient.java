package com.place2book.internal.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.ClassPathResource;
import java.io.IOException;

import tools.jackson.databind.ObjectMapper;

import com.place2book.internal.dto.DanskeBankTransactionsAPI.TransactionResponse;

/**
 * Client for Danske Bank's Account Transaction API  used to find payouts that were returned.
 * Currently reads from a local mock file
 */
@Component 
public class DanskeBankClient {
    private static final String RETURNED_PAYOUT_CODE = "PMNT-RCDT-RRTN";

    private final RestClient restClient;
    private final String accountId;
    private final String bookingDateFrom;
    private final String mockFile;
    
    private static final Logger log = LoggerFactory.getLogger(DanskeBankClient.class);

    /**
     * @param restClientBuilder builder from Spring
     * @param baseUrl           base bank account transaction URL
     * @param accountId         bank id of the account to read transactions from
     * @param bookingDateFrom   earliest booking date to fetch (yyyy-MM-dd)
     * @param mockFile          classpath file to read mock transactions
     */
    public DanskeBankClient(RestClient.Builder restClientBuilder,
                @Value("${danske-bank.transactions-base-url}") String baseUrl,
                @Value("${danske-bank.account-id}") String accountId,
                @Value("${danske-bank.booking-date-from}") String bookingDateFrom,
                @Value("${danske-bank.mock-file:}") String mockFile){
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
        this.accountId = accountId;
        this.bookingDateFrom = bookingDateFrom;
        this.mockFile = mockFile;
    }

    /**
     * Fetches the returned payouts, i.e. transactions with bank transaction code (RETURNED_PAYOUT_CODE)
     *
     * @return the transactions
     * @throws RestClientException if the API request fails
     * @throws IOException         if the mock file can't be read
     */
    public TransactionResponse returnedTransactions() throws IOException{
        if(!mockFile.isBlank()){
            String json = new ClassPathResource(mockFile).getContentAsString(StandardCharsets.UTF_8);
            log.debug(json);
            return new ObjectMapper().readValue(json, TransactionResponse.class);
        }
        TransactionResponse response = this.restClient.get()
            .uri("/accounts/{accountId}/transactions?bookingDateFrom={from}&bankTransactionCode={code}",
                accountId, bookingDateFrom, RETURNED_PAYOUT_CODE)
            .retrieve()
            .body(TransactionResponse.class);
        if(response == null || response.transactions() == null || response.transactions().isEmpty()){
            log.info("No returned transactions identified");
        }
        return response;
    }
}
