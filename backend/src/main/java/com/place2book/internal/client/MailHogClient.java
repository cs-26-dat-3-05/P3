package com.place2book.internal.client;

import com.place2book.internal.common.exceptions.NotFoundException;
import com.place2book.internal.model.Mail;
import com.place2book.internal.model.Mail.direction;
import com.place2book.internal.model.Mail.status;
import com.place2book.internal.service.EmailService;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import tools.jackson.core.JacksonException;
//import com.fasterxml.jackson.databind.JsonNode;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class MailHogClient implements MailInboxClient {
    @Value("${app.mail.from}") private String mail;
    
    private final RestClient restClient;
    private final EmailService mailService;
    
    private static final Logger log = LoggerFactory.getLogger(MailHogClient.class);
    
    public MailHogClient(EmailService mailService, @Value("${spring.mail.base-url}") String baseUrl) {
        this.mailService = mailService;
        this.restClient = RestClient.builder()
            .baseUrl(baseUrl)
            .build();
    }
    
    public ResponseEntity<Void> deleteMail(String mailhogId) {
        return restClient.delete()
            .uri("/api/v1/messages/" + mailhogId)
            .retrieve()
            .toBodilessEntity();
    }
    
    private ResponseEntity<String> getMails() {
        return restClient.get()
            .uri("/api/v2/messages")
            .retrieve()
                .toEntity(String.class);
    }
    
    public void fetchMails(List<Mail> mails) {
        ResponseEntity<String> mailsJson = getMails();
        if (!(mailsJson.getStatusCode().equals(HttpStatus.OK))) {
            throw new NotFoundException("Unable to fetch mailhog messages");
        }
        
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode node;
        try {
            node = objectMapper.readTree(mailsJson.getBody());
        } catch (JacksonException e) {
            log.error("Unable to parse mailhog messages response... aborting.", e);
            return;
        }
        for (JsonNode item : node.path("items")) {
            try {
                String domain = item.path("From").path("Domain").asString();
                String from = item.path("Content").path("Headers").path("From").get(0).asString();
                
                Optional<Long> caseIdOptional = mailService.findCaseIdByMail(from);
                if (domain.equals("place2book.dk") || caseIdOptional.isEmpty()) {
                    // skip if mail is not inbound or if mail is not associated with open case
                    continue;
                }
                
                Long caseId = caseIdOptional.get();                
                mails.add(createMail(item, caseId));
            } catch (Exception e) {
                log.error("Unable to process incoming mailhog mail", item.path("ID").asString(), e);
            }
        }            
    }
    
    private Mail createMail(JsonNode item, Long caseId) {
        Mail mail = new Mail();
        
        mail.setMailHogId(item.path("ID").asString());
        
        JsonNode headers = item.path("Content").path("Headers");
        
        mail.setCaseId(caseId);
        mail.setMessageId(headers.path("Message-ID").get(0).asString());
        if (headers.has("In-Reply-To")) {
            // mail might not have this field, if it's first mail in thread
            mail.setInReplyTo(headers.path("In-Reply-To").get(0).asString());
        }
        mail.setRecipient(item.path("Raw").path("To").get(0).asString());
        mail.setSender(item.path("Raw").path("From").asString());
        mail.setSubject(headers.path("Subject").get(0).asString());
        mail.setBody(item.path("Content").path("Body").asString());
        
        String timestamp = Instant.parse(item.path("Created").asString()).toString();
        LocalDateTime localDateTime = convertToLocalDateTime(timestamp);
        mail.setCreatedAt(localDateTime);
             
        mail.setDirection(direction.INCOMING);
        mail.setMailStatus(status.RECEIVED);
        return mail;
    }
    
    private LocalDateTime convertToLocalDateTime(String mailhogTime) {
        return Instant.parse(mailhogTime)
            .atZone(ZoneId.of("Europe/Copenhagen"))
            .toLocalDateTime();
    }
}
