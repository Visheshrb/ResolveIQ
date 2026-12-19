package com.resolveiq.config;

import com.resolveiq.entity.Comment;
import com.resolveiq.entity.KnowledgeDocument;
import com.resolveiq.entity.Organization;
import com.resolveiq.entity.Role;
import com.resolveiq.entity.Ticket;
import com.resolveiq.entity.TicketCategory;
import com.resolveiq.entity.TicketHistory;
import com.resolveiq.entity.TicketPriority;
import com.resolveiq.entity.TicketSequence;
import com.resolveiq.entity.TicketStatus;
import com.resolveiq.entity.User;
import com.resolveiq.repository.CommentRepository;
import com.resolveiq.repository.KnowledgeDocumentRepository;
import com.resolveiq.repository.OrganizationRepository;
import com.resolveiq.repository.TicketHistoryRepository;
import com.resolveiq.repository.TicketRepository;
import com.resolveiq.repository.TicketSequenceRepository;
import com.resolveiq.repository.UserRepository;
import com.resolveiq.service.AiIndexService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class DataSeeder implements CommandLineRunner {

    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final TicketSequenceRepository ticketSequenceRepository;
    private final TicketRepository ticketRepository;
    private final CommentRepository commentRepository;
    private final TicketHistoryRepository ticketHistoryRepository;
    private final KnowledgeDocumentRepository knowledgeDocumentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AiIndexService aiIndexService;

    public DataSeeder(
            OrganizationRepository organizationRepository,
            UserRepository userRepository,
            TicketSequenceRepository ticketSequenceRepository,
            TicketRepository ticketRepository,
            CommentRepository commentRepository,
            TicketHistoryRepository ticketHistoryRepository,
            KnowledgeDocumentRepository knowledgeDocumentRepository,
            PasswordEncoder passwordEncoder,
            AiIndexService aiIndexService
    ) {
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.ticketSequenceRepository = ticketSequenceRepository;
        this.ticketRepository = ticketRepository;
        this.commentRepository = commentRepository;
        this.ticketHistoryRepository = ticketHistoryRepository;
        this.knowledgeDocumentRepository = knowledgeDocumentRepository;
        this.passwordEncoder = passwordEncoder;
        this.aiIndexService = aiIndexService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.existsByEmailIgnoreCase("zara.a@example.net")) {
            return;
        }

        Organization org = new Organization();
        org.setName("Nimbus Labs");
        org.setSlug("nimbus-labs");
        organizationRepository.save(org);

        TicketSequence sequence = new TicketSequence();
        sequence.setOrganizationId(org.getId());
        sequence.setNextNumber(1013);
        ticketSequenceRepository.save(sequence);

        User admin = user(org, "Maya Chen", "zara.a@example.net", "Admin@123", Role.ADMIN);
        User agent = user(org, "Leo Martins", "leo.m@example.net", "Agent@123", Role.AGENT);
        User priya = user(org, "Priya Shah", "hannah.h@example.com", "Agent@123", Role.AGENT);
        User employee = user(org, "Arjun Patel", "rachel.c@example.org", "Employee@123", Role.EMPLOYEE);
        User nina = user(org, "Nina Brooks", "raj.g@example.com", "Employee@123", Role.EMPLOYEE);

        knowledge(org, admin, "NETWORK", "VPN connection troubleshooting",
                "If the company VPN fails after a laptop restart, confirm the user is on the corporate profile, reconnect using the latest VPN client, and reset the saved VPN credentials. If authentication still fails, unlock the account in the identity portal and ask the employee to retry on a wired or trusted Wi-Fi network.");
        knowledge(org, admin, "ACCOUNT", "Password reset and account unlock",
                "Employees who cannot sign in should first use the self-service reset link. If the account is locked after multiple attempts, an agent can unlock it from the identity console. Always verify the requester through their registered email before sharing temporary access.");
        knowledge(org, admin, "ACCESS", "Requesting access to business applications",
                "Software access requests need the application name, business reason, and manager approval. Standard tools such as Slack, Jira, and the CRM are provisioned within one business day after approval. Privileged admin access requires security review.");
        knowledge(org, admin, "HARDWARE", "Laptop will not boot or keeps freezing",
                "Ask the employee to disconnect docks, hold the power button for 20 seconds, and boot again. If the device still fails, collect the asset tag and arrange a loaner laptop. Recurring freezes after updates should be checked against the last device image.");
        knowledge(org, agent, "SOFTWARE", "Company website outage checklist",
                "When employees or customers report that the company website is unavailable, check the status page, confirm whether the issue is regional, and capture the exact error and timestamp. Escalate to engineering if the homepage or login flow is down for more than 10 minutes.");

        ticket(org, 1001, employee, agent, "Cannot access company VPN",
                "VPN connection fails after I restarted my laptop. I have a client call in 30 minutes and cannot reach internal tools.",
                TicketCategory.NETWORK, TicketPriority.HIGH, TicketStatus.IN_PROGRESS, 2,
                "I reset the VPN profile and asked Arjun to reconnect from the office network.");
        ticket(org, 1002, nina, agent, "Password reset not working",
                "The reset email never arrives. I already checked spam and tried twice this morning.",
                TicketCategory.ACCOUNT, TicketPriority.MEDIUM, TicketStatus.OPEN, 1, null);
        ticket(org, 1003, employee, priya, "Need access to Salesforce",
                "I joined the sales pod this week and still cannot open Salesforce. My manager already approved the request.",
                TicketCategory.ACCESS, TicketPriority.MEDIUM, TicketStatus.WAITING, 3, null);
        ticket(org, 1004, nina, priya, "Laptop freezes after Windows update",
                "Since yesterday's update the laptop freezes every few minutes, especially when I open Chrome and Teams together.",
                TicketCategory.HARDWARE, TicketPriority.HIGH, TicketStatus.IN_PROGRESS, 1, null);
        ticket(org, 1005, employee, agent, "Company website returns 502",
                "Customers cannot open the pricing page. I see a 502 Bad Gateway error on both mobile and desktop.",
                TicketCategory.SOFTWARE, TicketPriority.URGENT, TicketStatus.OPEN, 0, null);
        ticket(org, 1006, nina, agent, "VPN still disconnects on hotel Wi-Fi",
                "The VPN connects for a minute and then drops. This started after the same laptop restart issue last week.",
                TicketCategory.NETWORK, TicketPriority.HIGH, TicketStatus.OPEN, 0, null);
        ticket(org, 1007, employee, agent, "Outlook not syncing mail",
                "New emails are delayed by almost an hour. Restarting Outlook did not help.",
                TicketCategory.SOFTWARE, TicketPriority.MEDIUM, TicketStatus.RESOLVED, 5,
                "Rebuilt the Outlook profile and cleared the local cache. Mail is syncing normally.");
        ticket(org, 1008, nina, priya, "Need Figma editor access",
                "I can view files but cannot edit. Please grant editor access for the brand workspace.",
                TicketCategory.ACCESS, TicketPriority.LOW, TicketStatus.RESOLVED, 6,
                "Editor access granted after manager confirmation.");
        ticket(org, 1009, employee, agent, "VPN authentication failed again",
                "I cannot connect to VPN. The client says authentication failed even after I reset my password.",
                TicketCategory.NETWORK, TicketPriority.HIGH, TicketStatus.RESOLVED, 8,
                "Unlocked the account, refreshed VPN credentials, and confirmed a successful connection.");
        ticket(org, 1010, nina, priya, "Monitor flickering on docking station",
                "The external monitor flickers whenever the laptop is docked. HDMI cable swap did not help.",
                TicketCategory.HARDWARE, TicketPriority.LOW, TicketStatus.CLOSED, 10,
                "Replaced the dock firmware and issued a spare DisplayPort cable.");
        ticket(org, 1011, employee, null, "Cannot join weekly Zoom room",
                "The meeting link says the host has not started, but the meeting is already in progress for everyone else.",
                TicketCategory.SOFTWARE, TicketPriority.MEDIUM, TicketStatus.OPEN, 0, null);
        ticket(org, 1012, nina, agent, "Printer on 3rd floor is offline",
                "The finance printer shows offline for the whole team. We have invoices to print today.",
                TicketCategory.HARDWARE, TicketPriority.MEDIUM, TicketStatus.IN_PROGRESS, 1, null);

        try {
            aiIndexService.reindexOrganizationSync(org.getId());
        } catch (Exception ignored) {
            // AI service may not be running during first boot.
        }
    }

    private User user(Organization org, String name, String email, String password, Role role) {
        User user = new User();
        user.setOrganization(org);
        user.setFullName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        user.setActive(true);
        return userRepository.save(user);
    }

    private void knowledge(Organization org, User author, String category, String title, String content) {
        KnowledgeDocument document = new KnowledgeDocument();
        document.setOrganization(org);
        document.setCreatedBy(author);
        document.setCategory(category);
        document.setTitle(title);
        document.setContent(content);
        knowledgeDocumentRepository.save(document);
    }

    private void ticket(
            Organization org,
            int number,
            User creator,
            User assignee,
            String subject,
            String description,
            TicketCategory category,
            TicketPriority priority,
            TicketStatus status,
            int daysAgo,
            String resolution
    ) {
        Instant created = Instant.now().minus(daysAgo, ChronoUnit.DAYS).minus(3, ChronoUnit.HOURS);
        Ticket ticket = new Ticket();
        ticket.setOrganization(org);
        ticket.setTicketNumber("REQ-" + number);
        ticket.setSubject(subject);
        ticket.setDescription(description);
        ticket.setCategory(category);
        ticket.setPriority(priority);
        ticket.setStatus(status);
        ticket.setCreatedBy(creator);
        ticket.setAssignedTo(assignee);
        ticket.setCreatedAt(created);
        ticket.setUpdatedAt(created.plus(2, ChronoUnit.HOURS));
        if (status == TicketStatus.RESOLVED || status == TicketStatus.CLOSED) {
            ticket.setResolvedAt(created.plus(20, ChronoUnit.HOURS));
        }
        ticketRepository.save(ticket);

        history(ticket, creator, "CREATED", "Ticket created", created);
        if (assignee != null) {
            history(ticket, assignee, "ASSIGNED", "Assigned to " + assignee.getFullName(), created.plus(1, ChronoUnit.HOURS));
        }
        if (resolution != null) {
            Comment comment = new Comment();
            comment.setTicket(ticket);
            comment.setUser(assignee != null ? assignee : creator);
            comment.setBody(resolution);
            comment.setCreatedAt(created.plus(18, ChronoUnit.HOURS));
            commentRepository.save(comment);
            history(ticket, assignee, "STATUS_CHANGED", "Status changed to " + status.name(), created.plus(20, ChronoUnit.HOURS));
        }
    }

    private void history(Ticket ticket, User user, String action, String details, Instant when) {
        TicketHistory history = new TicketHistory();
        history.setTicket(ticket);
        history.setUser(user);
        history.setAction(action);
        history.setDetails(details);
        history.setCreatedAt(when);
        ticketHistoryRepository.save(history);
    }
}
