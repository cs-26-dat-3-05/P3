package com.place2book.internal.client;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class MailHogClient {
    private RestClient restClient;
    @Value("${app.mail.from}") private String mail;
    private String baseUrl = "http://mailhog:8025";
    
    public MailHogClient(RestClient restClient) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }
    
    public List<IncomingMail> fetchMails() {
        restClient.get()
            .uri("/api/v2/search?kind=to&query={addr}", mail)
            .retrieve()
            .body() //TODO: lav klasse som mails kan gemmes i
    }
    
}

// public record IncomingMail(
//     String externalId,
//     String messageId,
//     String InReplyTo,
//     String sender,
//     String subject,
//     String body){}
