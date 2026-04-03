package com.IssueCampus.Cims.services.serviceImpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.IssueCampus.Cims.entities.Issue;
import com.IssueCampus.Cims.repositories.IssueRepository;
import com.IssueCampus.Cims.services.SlaEscalationService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SlaEscalationServiceImpl implements SlaEscalationService {

    private final IssueRepository issueRepository;
    private final JavaMailSender mailSender;

    // This Cron expression means: "Run at minute 0 of every single hour"
    // For testing, change it to "*/10 * * * * *" to run every 10 seconds!
    @Override
    @Scheduled(cron = "0 0 * * * *") 
    @Transactional
    public void checkAndEscalateIssues() {
        log.info("SLA Engine waking up... Scanning for breached tickets.");

        // 1. Find all tickets where the current time is PAST the deadline
        List<Issue> breachedIssues = issueRepository.findNewlyBreachedIssues(LocalDateTime.now());

        if (breachedIssues.isEmpty()) {
            log.info("No SLA breaches found. All good!");
            return;
        }

        // 2. Loop through the bad tickets, flag them, and email the HOD
        for (Issue issue : breachedIssues) {
            
            // Flag it in the database
            issue.setSlaBreached(true);
            issue.setEscalationLevel(1); 
            
            // Send the automated warning email
            sendEscalationEmail(issue);

            log.warn("ESCALATED: Issue #{} has breached its 48-hour SLA!", issue.getId());
        }

        // 3. Save all the newly flagged issues back to the database
        issueRepository.saveAll(breachedIssues);
    }

    private void sendEscalationEmail(Issue issue) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("aakashmathur1311@gmail.com"); 
            message.setTo("mathuraakashkumar@gmail.com"); // Target email
            message.setSubject("URGENT: SLA Breach - Issue #" + issue.getId() + " - " + issue.getTitle());
            
            String emailBody = """
                WARNING: The following infrastructure issue has exceeded its 48-hour resolution SLA.
                
                Issue ID: %d
                Title: %s
                Category: %s
                Reported On: %s
                
                Immediate action is required by the maintenance team. This ticket has been flagged in red on the admin dashboard.
                """.formatted(issue.getId(), issue.getTitle(), issue.getCategory(), issue.getCreatedAt());

            message.setText(emailBody);
            mailSender.send(message);
            
        } catch (Exception e) {
            log.error("Failed to send escalation email for Issue #{}: {}", issue.getId(), e.getMessage());
        }
    }
    
}
