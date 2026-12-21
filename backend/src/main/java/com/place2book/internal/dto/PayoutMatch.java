package com.place2book.internal.dto;

/**
 * An event whose payout matches a returned transaction with the account it was paid to
 */
public record PayoutMatch (long organizerId, long eventId, String accPrefix, String accMain){
    
}
