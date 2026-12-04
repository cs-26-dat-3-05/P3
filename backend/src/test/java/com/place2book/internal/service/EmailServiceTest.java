package com.place2book.internal.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import com.place2book.internal.client.Place2BookClient;
import com.place2book.internal.model.Case;
import com.place2book.internal.model.Mail;
import com.place2book.internal.model.CaseStatus;
import com.place2book.internal.model.Organizer;
import com.place2book.internal.model.Mail.status;
import com.place2book.internal.repository.EmailRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {
    @Mock JavaMailSender mailSender;
    @Mock Place2BookClient p2bclient;
    @Mock EmailRepository mailRepo;
    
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
        when(p2bclient.getOrganizer(1L)).thenReturn(oo);
        
        mailService.requestBbanByMail(c);
        
        // correct mail is passed to send()
        verify(mailSender).send(argThat((SimpleMailMessage mail) -> {
                    return mail.getSubject().equals("Manglende konto nummer")
                        && mail.getText().contains(c.getRejectedRegistrationNumber()
                                                   + "-"
                                                   + c.getRejectedAccountNumber())
                        && mail.getText().contains(oo.get().getName())
                        && mail.getTo()[0].equals(oo.get().getEmail());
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
        
        when(p2bclient.getOrganizer(1L)).thenReturn(oo);
        doThrow(new MailSendException("stubbed MailSendException")).when(mailSender).send(any(SimpleMailMessage.class));
        
        mailService.requestBbanByMail(c);
        
        // assert that insert is called once, and mail status is marked FAIL
        verify(mailRepo).insert(argThat((Mail mail) -> {
                    return mail.getMailStatus() == status.FAIL;
                }));
    }
}
