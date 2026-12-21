package com.place2book.internal.dto.DanskeBankTransactionsAPI;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * The address of a creditor from Danske Bank
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PostalAddress(String streetName, String postCode, String townName, String country){}
