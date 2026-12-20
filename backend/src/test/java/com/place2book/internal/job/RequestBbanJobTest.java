package com.place2book.internal.job;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import com.place2book.internal.model.Case;
import com.place2book.internal.model.CaseStatus;
import com.place2book.internal.model.Mail;
import com.place2book.internal.model.Mail.status;
import com.place2book.internal.repository.EmailRepository;
import com.place2book.internal.service.CaseService;
import com.place2book.internal.service.EmailService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RequestBbanJobTest {
    @Mock EmailService mailService;
    @Mock EmailRepository mailRepo;
    @Mock CaseService caseService;
    @InjectMocks RequestBbanJob job;

    private Case caseWith(long id, CaseStatus s) {
        Case c = new Case();
        c.setId(id); c.setStatus(s);
        return c;
    }
    private Mail mailWith(status s) {
        Mail m = new Mail();
        m.setMailStatus(s);
        return m;
    }

    @Test
    void changesStatus_whenOrganizerIdentifiedAndMailSucceeds() {
        Case c = caseWith(1, CaseStatus.ORGANIZER_IDENTIFIED);
        when(mailRepo.findCasesToMail()).thenReturn(List.of(c));
        when(mailService.requestBbanByMail(c)).thenReturn(mailWith(status.SUCCESS));

        job.runJob();

        verify(caseService).changeStatus(1L, CaseStatus.BANK_DETAILS_REQUESTED, "system");
    }

    @Test
    void doesNotChangeStatus_whenAlreadyBankDetailsRequested() {
        Case c = caseWith(1, CaseStatus.BANK_DETAILS_REQUESTED);
        when(mailRepo.findCasesToMail()).thenReturn(List.of(c));
        when(mailService.requestBbanByMail(c)).thenReturn(mailWith(status.SUCCESS));

        job.runJob();

        verify(caseService, never()).changeStatus(anyLong(), any(), anyString());
    }

    @Test
    void doesNotChangeStatus_whenMailFails() {
        Case c = caseWith(1, CaseStatus.ORGANIZER_IDENTIFIED);
        when(mailRepo.findCasesToMail()).thenReturn(List.of(c));
        when(mailService.requestBbanByMail(c)).thenReturn(mailWith(status.FAIL));

        job.runJob();
        
        verify(caseService, never()).changeStatus(anyLong(), any(), anyString());
    }

    @Test
    void continuesWithNextCase_whenOneThrows() {
        Case bad = caseWith(1, CaseStatus.ORGANIZER_IDENTIFIED);
        Case good = caseWith(2, CaseStatus.ORGANIZER_IDENTIFIED);
        when(mailRepo.findCasesToMail()).thenReturn(List.of(bad, good));
        when(mailService.requestBbanByMail(bad)).thenThrow(new RuntimeException("exceotion"));
        when(mailService.requestBbanByMail(good)).thenReturn(mailWith(status.SUCCESS));

        job.runJob();

        verify(caseService).changeStatus(2L, CaseStatus.BANK_DETAILS_REQUESTED, "system");
    }
}
