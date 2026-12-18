package com.place2book.internal.client;

import java.util.List;

import com.place2book.internal.model.Mail;

public interface MailInboxClient {
    public void fetchMails(List<Mail> mails);
}
