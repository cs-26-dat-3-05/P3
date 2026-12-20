package com.place2book.internal.job;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.place2book.internal.client.MailHogClient;
import com.place2book.internal.model.Mail;
import com.place2book.internal.model.Mail.direction;
import com.place2book.internal.model.Mail.status;
import com.place2book.internal.service.EmailService;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ClassPathResource;

import mockwebserver3.MockResponse;
import mockwebserver3.MockWebServer;

@ExtendWith(MockitoExtension.class)
class FetchMailsJobTest {
    @Mock EmailService mailService;
    public static MockWebServer mailhog;
    public static MailHogClient mhClient;
    public static String json;
    
    @BeforeAll
    static void setUp() throws IOException {
        mailhog = new MockWebServer();
        mailhog.start();
        
        // load 3 mails used to stub later
        json = new ClassPathResource("mailhog/messages.json").getContentAsString(StandardCharsets.UTF_8);
    }
    
    @AfterAll
    static void tearDown() throws IOException {
        mailhog.close();
    }
    
    @BeforeEach
    public void init() {
        String baseUrl = "http://" + mailhog.getHostName() + ":" + mailhog.getPort();
        mhClient = new MailHogClient(mailService, baseUrl);
        
        // stub http response with mails
        mailhog.enqueue(new MockResponse.Builder()
                        .addHeader("Content-Type", "application/json")
                        .body(json)
                        .code(200)
                        .build());
        
        // stub findCaseIdByMail(), lenient since a test may find the case another way
        lenient().when(mailService.findCaseIdByMail("info@rekom.dk")).thenReturn(Optional.of(1L));
        lenient().when(mailService.findCaseIdByMail("fremmed@example.com")).thenReturn(Optional.empty());
    }
    
    @Test
    public void fetchMails_returnsOnlyValidMail_whenCaseOpen() {
        List<Mail> mails = new ArrayList<>();
        mhClient.fetchMails(mails);
        
        assertTrue(((Integer) mails.size()).equals(1));
        assertEquals(mails.getFirst().getSender(), "info@rekom.dk");
    }
    
    @Test
    public void fetchMails_returnsValidMailContent() {
        List<Mail> mails = new ArrayList<>();
        mhClient.fetchMails(mails);
        
        Mail mail = mails.getFirst();
        assertTrue(mail.getCaseId().equals(1L));
        assertTrue(mail.getMailHogId().equals("hg8htd1fD3Ooexi9aHGT7gcsQ8JTmuP3mrHlP8xeWOk=@mailhog.example"));
        assertTrue(mail.getMessageId().equals("<reply-1@rekom.dk>"));
        assertTrue(mail.getInReplyTo().equals("<case-1.test@place2book.dk>"));
        assertTrue(mail.getRecipient().equals("no-reply@place2book.dk"));
        assertTrue(mail.getSender().equals("info@rekom.dk"));
        assertTrue(mail.getSubject().equals("Re: Manglende konto nummer"));
        assertTrue(mail.getBody().equals("Hej, mit nye kontonummer er 1234-5678901234. Håber det går hurtigt!"));
        assertNull(mail.getSentAt());
        assertTrue(mail.getMailStatus().equals(status.RECEIVED));
        assertTrue(mail.getDirection().equals(direction.INCOMING));

    }
    
    // @Test
    // public void fetchMails_throwsOnUnidentifiedMails() {
    //     Exception expected = assertThrows(Exception.class, () -> {
    //             List<Mail> mails = new ArrayList<>();
    //             mhClient.fetchMails(mails);
    //         });
    //     assertTrue(expected.getMessage().contains("Unable to process incoming mailhog mail"));
    // }
    
    @Test
    public void fetchMails_skipsOutgoingMails() {
        lenient().when(mailService.findCaseIdByMail("no-reply@place2book.dk")).thenReturn(Optional.of(2L));
        List<Mail> mails = new ArrayList<>();
        mhClient.fetchMails(mails);
        
        assertTrue(((Integer) mails.size()).equals(1));
        assertFalse(mails.getFirst().getSender().equals("no-reply@place2book.dk"));
    }
    
    @Test
    public void fetchMails_usesCaseOfRepliedMail_beforeSendersNewestCase() {
        when(mailService.findCaseIdByMessageId("<case-1.test@place2book.dk>")).thenReturn(Optional.of(5L));
        List<Mail> mails = new ArrayList<>();
        mhClient.fetchMails(mails);
        
        assertEquals(1, mails.size());
        assertEquals(5L, mails.getFirst().getCaseId());
    }
}
