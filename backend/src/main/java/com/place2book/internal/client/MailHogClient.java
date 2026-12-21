package com.place2book.internal.client;

import com.place2book.internal.common.exceptions.NotFoundException;
import com.place2book.internal.model.Mail;
import com.place2book.internal.model.Mail.direction;
import com.place2book.internal.model.Mail.status;
import com.place2book.internal.service.EmailService;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Reads and deletes mails through the HTTP API of MailHog
 */
@Component
public class MailHogClient implements MailInboxClient {
    private final RestClient restClient;
    private final EmailService mailService;
    
    private static final Logger log = LoggerFactory.getLogger(MailHogClient.class);
    
    // MailHog ids of mails that couldn't be processed
    private final Set<String> failedMailHogIds = ConcurrentHashMap.newKeySet();
    
    public MailHogClient(EmailService mailService, @Value("${spring.mail.base-url}") String baseUrl) {
        this.mailService = mailService;
        this.restClient = RestClient.builder()
            .baseUrl(baseUrl)
            .build();
    }
    
    /**
     * Deletes a mail from MailHog
     *
     * @param mailhogId MailHog id of the mail
     */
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
    
    /**
     * Mails sent by us and mails without a matching case are skipped
     *
     * @throws NotFoundException if MailHog answers with a success status other than 200
     */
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
            String mailHogId = item.path("ID").asString();
            if (failedMailHogIds.contains(mailHogId)) {
                // already logged
                continue;
            }
            try {
                String domain = item.path("From").path("Domain").asString();
                if (domain.equals("place2book.dk")) {
                    // sent by us
                    continue;
                }
                
                JsonNode headers = item.path("Content").path("Headers");
                String from = firstHeader(headers, "From");
                Optional<Long> caseIdOptional = findCaseId(headers, from);
                if (caseIdOptional.isEmpty()) {
                    // not related to a case
                    continue;
                }
                
                mails.add(createMail(item, caseIdOptional.get()));
            } catch (Exception e) {
                failedMailHogIds.add(mailHogId);
                log.error("Unable to process incoming mailhog mail {}, skipping it from now on", mailHogId, e);
            }
        }            
    }
    
    /**
     * Finds the case a mail belongs to: the case of the mail it replies to if known,
     * otherwise the sender's newest open case
     */
    private Optional<Long> findCaseId(JsonNode headers, String from) {
        String inReplyTo = firstHeader(headers, "In-Reply-To");
        if (inReplyTo != null) {
            Optional<Long> caseId = mailService.findCaseIdByMessageId(inReplyTo);
            if (caseId.isPresent()) {
                return caseId;
            }
        }
        return mailService.findCaseIdByMail(from);
    }
    
    /**
     * Returns the first value of a header or null if the mail doesn't have it.
     */
    private String firstHeader(JsonNode headers, String name) {
        JsonNode values = headers.path(name);
        return values.isArray() && !values.isEmpty() ? values.get(0).asString() : null;
    }
    
    /**
     * Maps a MailHog message to an incoming {@link Mail} on the given case.
     */
    private Mail createMail(JsonNode item, Long caseId) {
        Mail mail = new Mail();
        
        mail.setMailHogId(item.path("ID").asString());
        
        JsonNode headers = item.path("Content").path("Headers");
        
        mail.setCaseId(caseId);
        // null if the header is missing, e.g. In-Reply-To on the first mail in a thread
        mail.setMessageId(firstHeader(headers, "Message-ID"));
        mail.setInReplyTo(firstHeader(headers, "In-Reply-To"));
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
    
    /**
     * Converts MailHog's timestamp to Danish local time.
     */
    private LocalDateTime convertToLocalDateTime(String mailhogTime) {
        return Instant.parse(mailhogTime)
            .atZone(ZoneId.of("Europe/Copenhagen"))
            .toLocalDateTime();
    }
}
