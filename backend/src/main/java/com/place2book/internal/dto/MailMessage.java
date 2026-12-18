package com.place2book.internal.dto;

import java.time.LocalDateTime;

public record MailMessage(String mailhogId, String from, String to, String inReplyTo, String subject, String body, LocalDateTime date){}
