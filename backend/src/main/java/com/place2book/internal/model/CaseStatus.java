package com.place2book.internal.model;

public enum CaseStatus {
    REGISTERED, // 1. Returned payout registered
    ORGANIZER_IDENTIFIED, // 2. Organizer identified
    BANK_DETAILS_REQUESTED, // 3. New bank details requested by mail
    BANK_DETAILS_RECEIVED, // 4. New bank details entered
    RETRANSFERRED // 5. Payout sent again
}
