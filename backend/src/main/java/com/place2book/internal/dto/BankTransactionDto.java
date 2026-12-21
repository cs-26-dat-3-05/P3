package com.place2book.internal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A bank transaction in the format used by the import
 */
public record BankTransactionDto(
    String ulid,
    LocalDate bookingDate,
    BigDecimal amount,
    String currency,
    String remittanceText,
    String bankTransactionCode
    ){}
