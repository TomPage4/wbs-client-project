package uk.ac.cf.clientprojectgpten.general.service;

import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@Service
@AllArgsConstructor
@PreAuthorize("hasAnyRole('WBS_ADMIN', 'HOSPITAL_ADMIN')")
public class EmailService {

    JavaMailSender mailSender;

    @Async
    public void sendEmail(
            String toEmail,
            String subject,
            String body
    ) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom("noreply@page1studios.com");
        message.setTo(toEmail);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }

    public String wbsEmailBody(String firstName, String email, String password) {

        return "Hello " + firstName + ",\n" +
                "An administrator account has been created for you on the Welsh Blood Service system.\n" +
                "Email: " + email + "\n" +
                "Password: " + password + "\n\n" +
                "Regards,\n" +
                "Welsh Blood Service Team";
    }

    public String wbsPasswordResetEmailBody(String firstName, String password) {

        return "Hello " + firstName + ",\n" +
                "Your hospital admin password has been reset by a WBS administrator.\n" +
                "New password: " + password + "\n\n" +
                "Regards," +
                "\nWelsh Blood Service";
    }

    public String adminPasswordResetEmailBody(String firstName, String password) {

        return "Hello " + firstName + ",\n" +
                "Your hospital user password has been reset by a hospital administrator.\n" +
                "New password: " + password + "\n\n" +
                "Regards," +
                "\nWelsh Blood Service";
    }
}
