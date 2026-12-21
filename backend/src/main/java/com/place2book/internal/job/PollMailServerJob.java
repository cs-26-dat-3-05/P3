package com.place2book.internal.job;

import java.util.ArrayList;
import java.util.List;

import com.place2book.internal.client.MailHogClient;
import com.place2book.internal.model.Mail;
import com.place2book.internal.repository.EmailRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Moves incoming mails from the mail server into our database.
 */
@Component
public class PollMailServerJob {
    private final MailHogClient mhClient;
    private final EmailRepository mailRepo;
    
    private static final Logger log = LoggerFactory.getLogger(PollMailServerJob.class);
    
    PollMailServerJob(MailHogClient mhClient, EmailRepository mailRepo) {
        this.mhClient = mhClient;
        this.mailRepo = mailRepo;
    }
    
    /**
     * Runs every 5 seconds. A mail is deleted from the mail server once it is saved. If either
     * step fails, the mail stays there and is tried again on the next run.
     */
    @Scheduled(fixedRate = 5000)
    void run() {
        List<Mail> mails = new ArrayList<>();
        try {
            mhClient.fetchMails(mails);
        } catch (Exception e) {
            log.warn("Could not fetch mails from MailHog: {}", e.getMessage());
            return;
        }
        for (Mail mail : mails) {
            try {
                // already saved if an earlier run failed to delete it
                if (mail.getMessageId() == null || !mailRepo.existsByMessageId(mail.getMessageId())) {
                    mailRepo.insert(mail);
                }
                mhClient.deleteMail(mail.getMailHogId());
            } catch (Exception e) {
                log.error("Could not save incoming mail {}", mail.getMailHogId(), e);
            }
        }
    }
}
