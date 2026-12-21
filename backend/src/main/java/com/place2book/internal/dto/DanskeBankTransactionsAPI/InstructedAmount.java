package com.place2book.internal.dto.DanskeBankTransactionsAPI;

/**
 * The original amount of a transaction from Danske Bank
 */
public record InstructedAmount(String currency, String amount){}