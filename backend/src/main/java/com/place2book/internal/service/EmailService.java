package com.place2book.internal.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.place2book.internal.common.exceptions.NotFoundException;
import com.place2book.internal.dto.SendMailRequest;
import com.place2book.internal.model.Case;
import com.place2book.internal.model.CaseStatus;
import com.place2book.internal.model.Mail;
import com.place2book.internal.model.Mail.direction;
import com.place2book.internal.model.Mail.status;
import com.place2book.internal.repository.EmailRepository;
import com.place2book.internal.model.Organizer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

/**
 * Sends mails on cases and saves them
 */
@Service
public class EmailService {
    //private String Place2BookEmail;
    @Value("${app.mail.from.no-reply}")
    private String Place2BookMailNoReply;
    @Value("${app.mail.from.customer-service}")
    private String Place2BookMailCusomerService;

    private final JavaMailSender mailSender;
    private final EmailRepository mailRepo;
    private final CaseService caseService;

    EmailService(JavaMailSender mailSender, EmailRepository mailRepo, CaseService caseService) {
        this.mailSender = mailSender;
        this.mailRepo = mailRepo;
        this.caseService = caseService;
    }

    /**
     * Creates a unique Message-ID used to match replies to the case
     */
    private String generateMessageId(long caseId) {
        return "<case-%d.%s@place2book.dk>".formatted(caseId, UUID.randomUUID().toString());
    }

    /**
     * Returns all mails on a case, oldest first
     */
    public List<Mail> getMails(Long caseId) {
        return mailRepo.findMailThreadByCaseId(caseId);
    }

    /**
     * Sends a mail and saves it on the case
     *
     * @return the saved mail, with status FAIL if it couldn't be sent
     * @throws NotFoundException if the case does not exist
     */
    public Mail sendMail(Long caseId, SendMailRequest req) {
        caseService.findById(caseId);

        Mail m = new Mail();
        m.setCaseId(caseId);
        m.setMessageId(generateMessageId(caseId));
        m.setSender(Place2BookMailCusomerService);
        m.setRecipient(req.to());
        m.setSubject(req.subject());
        m.setBody(req.body());
        m.setDirection(direction.OUTGOING);
        m.setCreatedAt(LocalDateTime.now());

        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, false, "UTF-8");
            helper.setTo(m.getRecipient());
            helper.setFrom(m.getSender());
            helper.setSubject(m.getSubject());
            helper.setText(m.getBody());
            msg.setHeader("Message-ID", m.getMessageId());

            mailSender.send(msg);
            m.setMailStatus(status.SUCCESS);
            return mailRepo.insert(m);
        } catch (MailException | MessagingException e) {
            m.setMailStatus(status.FAIL);
            return mailRepo.insert(m);
        }
    }

    /**
     * Builds the mail that asks the organizer for new bank details
     */
    private Mail buildBbanRequestMail(Case _case) {
        Mail mail = new Mail();
        Organizer o = mailRepo.findOrganizerById(_case.getOrganizerId())
            .orElseThrow(() -> new NotFoundException("Organizer with id " + _case.getOrganizerId() + " not found"));
        mail.setCaseId(_case.getId());
        mail.setMessageId(generateMessageId(_case.getId()));
        mail.setSender(Place2BookMailNoReply);
        mail.setDirection(direction.OUTGOING);
        mail.setRecipient(o.getEmail());
        mail.setSubject("Manglende konto nummer");
        mail.setBody(
            "Hej " + o.getName() + "\n\n"
            + "Vi har forsøgt at overføre " + _case.getAmount() + " DKK "
            + "til din bankkonto (" + _case.getRejectedRegistrationNumber()
            + "-" + _case.getRejectedAccountNumber() + "), men overførslen "
            + "er desværre blevet afvist af din bank.\n\n"
            + "For at vi kan gennemføre overførslen, bedes du venligst "
            + "opdatere dine kontooplysninger under din profil på vores hjemmeside.\n\n"
            + "Når dine oplysninger er blevet opdateret, kan vi forsøge "
            + "at gennemføre overførslen igen.\n\n"
            + "Hvis du har nogle spørgsmål, ræk venligst ud på kundeservice@place2book.dk\n\n"
            + "Med venlig hilsen\n"
            + "Kundeservice");
        mail.setCreatedAt(LocalDateTime.now());
        return mail;
    }

    /**
     * Asks the organizer of a case for new bank details by mail and saves the mail
     *
     * @return the saved mail, with status FAIL if it couldn't be sent
     * @throws RuntimeException if the case isn't waiting for new bank details
     */
    public Mail requestBbanByMail(Case _case) {
        if (!caseHasCorrectStatus(_case)) {
            throw new RuntimeException("Illegal state for case id: " + _case.getId());
        }

        Mail mail = buildBbanRequestMail(_case);

        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, false, "UTF-8");
            helper.setTo(mail.getRecipient());
            helper.setFrom(mail.getSender());
            helper.setSubject(mail.getSubject());
            helper.setText(mail.getBody());
            msg.setHeader("Message-ID", mail.getMessageId());

            mailSender.send(msg);
            mail.setMailStatus(status.SUCCESS);
            return mailRepo.insert(mail);
        } catch (MailException | MessagingException e) {
            mail.setMailStatus(status.FAIL);
            return mailRepo.insert(mail);
        }
    }

    /**
     * Checks if the case is waiting for new bank details
     */
    private boolean caseHasCorrectStatus(Case _case) {
        return _case.getStatus() == CaseStatus.ORGANIZER_IDENTIFIED
            || _case.getStatus() == CaseStatus.BANK_DETAILS_REQUESTED;
    }

    /**
     * Finds the newest open case of the organizer with the given email
     */
    public Optional<Long> findCaseIdByMail(String mail) {
        return mailRepo.findCaseIdByMail(mail);
    }

    /**
     * Finds the case of the mail with the given Message-ID
     */
    public Optional<Long> findCaseIdByMessageId(String messageId) {
        return mailRepo.findCaseIdByMessageId(messageId);
    }
}
