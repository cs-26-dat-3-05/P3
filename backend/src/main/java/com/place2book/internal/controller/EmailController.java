package com.place2book.internal.controller;

import java.util.List;

import com.place2book.internal.dto.SendMailRequest;
import com.place2book.internal.model.Mail;
import com.place2book.internal.service.EmailService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("api/cases")
class EmailController {
    private final EmailService mailService;
    
    EmailController(EmailService mailService) {
        this.mailService = mailService;
    }
    
    @PostMapping("/{caseId}/mails")
    public Mail sendMail(@PathVariable Long caseId, 
                                    @Valid @RequestBody
                                    SendMailRequest req) {
        return mailService.sendMail(caseId, req);
    }
    
    @GetMapping("/{caseId}/mails")
    public List<Mail> getMails(@PathVariable Long id) {
        return mailService.getMails(id);
    }
}
