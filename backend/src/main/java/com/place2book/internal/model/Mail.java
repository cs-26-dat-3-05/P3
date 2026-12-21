package com.place2book.internal.model;

import java.time.LocalDateTime;

/**
 * A mail sent or received on a case
 */
public class Mail {
    private Long id;
    private Long caseId;
    private String messageId;
    private String mailhogId; // only set on mails fetched from MailHog
    private String inReplyTo; // messageId of the mail it replies to
    private String sender;
    private direction direction;
    private String subject;
    private String body;
    private String recipient;
    private LocalDateTime createdAt;
    private LocalDateTime sentAt; // null if the mail is incoming or failed
    private status mailStatus;
    public enum status {
        FAIL,
        SUCCESS,
        RECEIVED // incoming mails
    }
    public enum direction {
        OUTGOING,
        INCOMING
    }
    
    public Mail() {

    }

    public String getMailHogId() {
        return mailhogId;
    }
    
    public String setMailHogId(String mailhogId) {
        return this.mailhogId = mailhogId;
    }
    
    public String getMessageId() {
        return messageId;
    }
    
    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }
    
    public String getInReplyTo() {
        return inReplyTo;
    }
    
    public void setInReplyTo(String inReplyTo) {
        this.inReplyTo = inReplyTo;
    }
    
    public String getSender() {
        return sender;
    }
    
    public void setSender(String sender) {
        this.sender = sender;
    }
    
    public direction getDirection() {
        return direction;
    }
    
    public void setDirection(direction direction) {
        this.direction = direction;
    }
    
    public status getMailStatus() {
        return mailStatus;
    }
    
    public void setMailStatus(status status) {
        this.mailStatus = status;
    }
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCaseId() {
        return caseId;
    }

    public void setCaseId(Long caseId) {
        this.caseId = caseId;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Mail{" +
            "id=" + id +
            ", caseId=" + caseId +
            ", messageId='" + messageId + '\'' +
            ", inReplyTo='" + inReplyTo + '\'' +
            ", sender='" + sender + '\'' +
            ", recipient='" + recipient + '\'' +
            ", direction=" + direction +
            ", mailStatus=" + mailStatus +
            ", subject='" + subject + '\'' +
            ", createdAt=" + createdAt +
            ", sentAt=" + sentAt +
            ", body='" + body + '\'' +
            '}';
    }
}
