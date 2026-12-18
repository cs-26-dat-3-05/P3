package com.place2book.internal.job;

import java.util.ArrayList;
import java.util.List;

import com.place2book.internal.client.MailHogClient;
import com.place2book.internal.model.Mail;
import com.place2book.internal.repository.EmailRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PollMailServerJob {
    private final MailHogClient mhClient;
    private final EmailRepository mailRepo;
    
    PollMailServerJob(MailHogClient mhClient, EmailRepository mailRepo) {
        this.mhClient = mhClient;
        this.mailRepo = mailRepo;
    }
    
    @Scheduled(fixedRate = 5000)
    void run() {
        List<Mail> mails = new ArrayList<>();
        mhClient.fetchMails(mails);
        for (Mail mail : mails) {
            mailRepo.insert(mail);
            mhClient.deleteMail(mail.getMailHogId());
        }
    }
}
