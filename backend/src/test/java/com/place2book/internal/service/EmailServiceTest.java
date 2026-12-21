package com.place2book.internal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import com.place2book.internal.client.Place2BookClient;
import com.place2book.internal.common.exceptions.NotFoundException;
import com.place2book.internal.dto.SendMailRequest;
import com.place2book.internal.model.Case;
import com.place2book.internal.model.Mail;
import com.place2book.internal.model.CaseStatus;
import com.place2book.internal.model.Organizer;
import com.place2book.internal.model.Mail.status;
import com.place2book.internal.repository.EmailRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {
    @Mock JavaMailSender mailSender;
    @Mock EmailRepository mailRepo;
    @Mock CaseService caseService;
    
    @InjectMocks
    EmailService mailService;
    
    private Optional<Organizer> createOrganizer(String name, String email) {
        Organizer o = new Organizer();
        o.setName(name);
        o.setEmail(email);
        return Optional.of(o);
    }

    private Case createCase(long caseId, String orgId, String regNo, String accNo, BigDecimal amount, CaseStatus status) {
        Case c = new Case();
        c.setId(caseId);
        c.setOrganizerId(orgId);
        c.setRejectedRegistrationNumber(regNo);
        c.setRejectedAccountNumber(accNo);
        c.setAmount(amount);
        c.setStatus(status);
        return c;
    }

    @Test
    void requestBbanByMail_sendsCorrectEmail_andInsertsEmail() {
        Case c = createCase(1, "1", "1234", "56789012", BigDecimal.valueOf(67), CaseStatus.ORGANIZER_IDENTIFIED);
        Optional<Organizer> oo = createOrganizer("Anton", "anton@aau.dk");
        when(mailRepo.findOrganizerById("1")).thenReturn(oo);
        when(mailSender.createMimeMessage()).thenReturn((new MimeMessage((Session) null)));
        // stub DI'ed mail field, since
        ReflectionTestUtils.setField(mailService, "Place2BookMailNoReply", "no-reply@place2book.dk");
        
        mailService.requestBbanByMail(c);
        
        // correct mail is passed to send()
        verify(mailSender).send(argThat((MimeMessage mail) -> {
                    try {
                        return mail.getSubject().equals("Manglende konto nummer")
                            && mail.getContent().toString().contains(
                                c.getRejectedRegistrationNumber()
                                + "-"
                                + c.getRejectedAccountNumber())
                            && mail.getContent().toString().contains(oo.get().getName())
                        && mail.getAllRecipients()[0].toString().equals(oo.get().getEmail());
                    } catch (Exception e) {
                        return false;
                    }
        }));
        
        // insert is called once, and mail status is set to success
        verify(mailRepo).insert(argThat((Mail mail) -> {
            return mail.getMailStatus() == status.SUCCESS;
                }));
    }
    
    @Test
    void requestBbanByMail_throwsRuntimeException_withWrongfulCaseStatus() {
        Case c = createCase(1, "1", "1234", "56789012", BigDecimal.valueOf(67), CaseStatus.RETRANSFERRED);
        
        Exception ex = assertThrows(RuntimeException.class, () -> {
            mailService.requestBbanByMail(c);
        });
        
        String expected = "Illegal state for case id: " + c.getId();
        assertTrue(ex.getMessage().contains(expected));
    }
    
    @Test
    void requestBbanByMail_setsMailStatusFail_onMailException() {
        Case c = createCase(1, "1", "1234", "56789012", BigDecimal.valueOf(67), CaseStatus.ORGANIZER_IDENTIFIED);
        Optional<Organizer> oo = createOrganizer("Anton", "anton@aau.dk");
        
        when(mailRepo.findOrganizerById("1")).thenReturn(oo);
        when(mailSender.createMimeMessage()).thenReturn((new MimeMessage((Session) null)));
        ReflectionTestUtils.setField(mailService, "Place2BookMailNoReply", "no-reply@place2book.dk");
        doThrow(new MailSendException("cannot send")).when(mailSender).send(any(MimeMessage.class));
        
        mailService.requestBbanByMail(c);
        
        // assert that insert is called once, and mail status is marked FAIL
        verify(mailRepo).insert(argThat((Mail mail) -> {
                    return mail.getMailStatus() == status.FAIL;
                }));
    }
    
    @Test
    void sendMail_savesTheMessageIdItSends() throws Exception {
        when(mailSender.createMimeMessage()).thenReturn((new MimeMessage((Session) null)));
        ReflectionTestUtils.setField(mailService, "Place2BookMailCusomerService", "kundeservice@place2book.dk");
        
        mailService.sendMail(1L, new SendMailRequest("anton@aau.dk", "Emne", "Tekst"));
        
        ArgumentCaptor<MimeMessage> sent = ArgumentCaptor.forClass(MimeMessage.class);
        ArgumentCaptor<Mail> saved = ArgumentCaptor.forClass(Mail.class);
        verify(mailSender).send(sent.capture());
        verify(mailRepo).insert(saved.capture());
        
        // the Message-ID header of the sent mail is the one saved in the db, so replies can be matched
        String header = sent.getValue().getHeader("Message-ID")[0];
        assertTrue(header.startsWith("<case-1."));
        assertEquals(header, saved.getValue().getMessageId());
    }
    
    @Test
    void sendMail_throwsNotFound_andSendsNothing_whenCaseDoesNotExist() {
        when(caseService.findById(99L)).thenThrow(new NotFoundException("Case with id 99 not found"));
        
        assertThrows(NotFoundException.class, () ->
            mailService.sendMail(99L, new SendMailRequest("anton@aau.dk", "Emne", "Tekst")));
        
        verify(mailSender, never()).send(any(MimeMessage.class));
        verify(mailRepo, never()).insert(any());
    }
}
