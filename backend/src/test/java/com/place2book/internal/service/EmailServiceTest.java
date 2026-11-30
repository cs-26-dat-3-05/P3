package com.place2book.internal.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import com.place2book.internal.client.Place2BookClient;
import com.place2book.internal.model.Case;
import com.place2book.internal.model.CaseStatus;
import com.place2book.internal.model.Organizer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {
    @Mock JavaMailSender mailSender;
    @Mock Place2BookClient p2bclient;
    
    @InjectMocks
    EmailService mailService;
    
    private Optional<Organizer> createOrganizer(String name, String email) {
        Organizer o = new Organizer();
        o.setName(name);
        o.setEmail(email);
        return Optional.of(o);
    }

    private Case createCase(String orgId, String regNo, String accNo, BigDecimal amount) {
        Case c = new Case();
        c.setOrganizerId(orgId);
        c.setRejectedRegistrationNumber(regNo);
        c.setRejectedAccountNumber(accNo);
        c.setAmount(amount);
        return c;
    }

    @Test
    void requestBbanByMail_sendsCorrectEmail() {
        Case c = createCase("1", "1234", "56789012", BigDecimal.valueOf(67));
        Optional<Organizer> oo = createOrganizer("Anton", "anton@aau.dk");
        when(p2bclient.getOrganizer(1L)).thenReturn(oo);
        
        mailService.requestBbanByMail(c);
        
        verify(mailSender).send(argThat((SimpleMailMessage mail) -> {
                    return mail.getSubject().equals("Manglende konto nummer")
                        && mail.getText().contains(c.getRejectedRegistrationNumber()
                                                   + "-"
                                                   + c.getRejectedAccountNumber())
                        && mail.getText().contains(oo.get().getName())
                        && mail.getTo()[0].equals(oo.get().getEmail());
                }));
    }
    
    // TODO: decide later how to handle MailException
    // @Test
    // void incorrectCaseFields_marksMailStatusFail() {
    //     Case c = createCase("1", "1234", "56789012", BigDecimal.valueOf(67));
    //     Optional<Organizer> oo = createOrganizer("Anton", "anton@aau.dk");
    //     when(p2bclient.getOrganizer(1L)).thenReturn(oo);
        
    //     mailService.requestBbanByMail(c);
    // }
}
