package com.place2book.internal.client;

import java.util.List;

import com.place2book.internal.model.Mail;

/**
 * Reads incoming mails from a mail server.
 */
public interface MailInboxClient {
    /**
     * Adds the incoming mails that belong to a case to the list.
     *
     * @param mails list the mails are added to
     */
    public void fetchMails(List<Mail> mails);
}
