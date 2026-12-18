package com.place2book.internal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendMailRequest(@NotBlank @Size(max = 254) @Email String to, 
                              @NotBlank @Size(max = 254) String subject,
                              @NotBlank @Size(max = 10000) String body) {}
