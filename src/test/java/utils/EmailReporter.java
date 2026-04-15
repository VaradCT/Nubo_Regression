package utils;

import jakarta.mail.*;
import jakarta.mail.internet.*;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;

/**
 * Sends the Extent Report HTML file as an email attachment via Gmail SMTP.
 */
public class EmailReporter {

    private static final String FROM_EMAIL = "adam7test7@gmail.com";
    private static final String TO_EMAIL   = "adam7test7@gmail.com";
    private static final String APP_PASSWORD = "bcoj dtnh dwoi xlig";

    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final int    SMTP_PORT = 587;

    private EmailReporter() { }

    /**
     * Send the report file as an email attachment.
     *
     * @param reportFilePath path to the HTML report file
     */
    public static void sendReport(String reportFilePath) {
        if (reportFilePath == null || !new File(reportFilePath).exists()) {
            System.err.println("[EmailReporter] Report file not found: " + reportFilePath);
            return;
        }

        // SMTP properties
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", String.valueOf(SMTP_PORT));

        // Authenticate
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, APP_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(TO_EMAIL));

            // Subject with timestamp
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
            message.setSubject("Nubo Regression " + timestamp);

            // Body text
            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText("Hi,\n\nPlease find the attached Nubo Regression Suite report.\n\n"
                    + "Report generated: " + timestamp + "\n\n"
                    + "— Nubo Automation");

            // Attachment
            MimeBodyPart attachmentPart = new MimeBodyPart();
            attachmentPart.attachFile(new File(reportFilePath));

            // Combine parts
            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(textPart);
            multipart.addBodyPart(attachmentPart);
            message.setContent(multipart);

            // Send
            Transport.send(message);
            System.out.println("[EmailReporter] Report emailed successfully to " + TO_EMAIL);

        } catch (Exception e) {
            System.err.println("[EmailReporter] Failed to send report email: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
