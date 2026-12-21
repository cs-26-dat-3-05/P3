package com.place2book.internal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BankTransactionDto(
    String ulid,
    LocalDate bookingDate,
    BigDecimal amount,
    String currency,
    String remittanceText,
    String bankTransactionCode
    // String registrationNumber,
    // String accountNumber
    ){}
