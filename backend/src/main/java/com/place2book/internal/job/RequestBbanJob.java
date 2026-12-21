package com.place2book.internal.job;

import java.util.List;

import com.place2book.internal.model.Case;
import com.place2book.internal.model.CaseStatus;
import com.place2book.internal.model.Mail;
import com.place2book.internal.model.Mail.status;
import com.place2book.internal.repository.EmailRepository;
import com.place2book.internal.service.CaseService;
import com.place2book.internal.service.EmailService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Asks organizers by mail to update their bank details (BBAN) after a payout was returned.
 */
@Component
public class RequestBbanJob {
    private final EmailService mailService;
    private final EmailRepository mailRepo;
    private final CaseService caseService;
    
    RequestBbanJob(EmailService mailService, EmailRepository mailRepo, CaseService caseService) {
        this.mailService = mailService;
        this.mailRepo = mailRepo;
        this.caseService = caseService;
    }
    
    private static final Logger log = LoggerFactory.getLogger(RequestBbanJob.class);
    
    /**
     * Sends a request for each case still waiting for new bank details, and marks the case as
     * BANK_DETAILS_REQUESTED after the first successful mail.
     */
    @Scheduled(cron = "${app.job.cron}")
    public void runJob() {
        List<Case> cases = mailRepo.findCasesToMail();
        for (Case c : cases) {
            try {
                Mail mail = mailService.requestBbanByMail(c);
                if (mail.getMailStatus() == status.SUCCESS && c.getStatus() == CaseStatus.ORGANIZER_IDENTIFIED) {
                    caseService.changeStatus(c.getId(), CaseStatus.BANK_DETAILS_REQUESTED, "system");
                }
            } catch(Exception e) {
                log.error("Could not request BBAN for case id: " + c.getId(), e);
            }
        }
    }
}
