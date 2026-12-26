package com.automation.utils;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.io.File;
import java.util.Properties;

public class EmailSender {
    public static void sendReportToManager() {
        String fromEmail = "vijay@gmail.com";
        String appPassword = "imtk jjji iexw nwyy"; // <-- YAHAN APNA 16 DIGIT APP PASSWORD DALO
        String managerEmail = "vijay@gmail.com"; // <-- ISI PAR JAYEGA

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, appPassword);
            }
        });

        try {
            Message msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(fromEmail));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(managerEmail));
            msg.setSubject("Amazon Login Automation - Test Execution Report | " + java.time.LocalDate.now());

            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText("Hi Sir,\n\n"
                + "Please find attached the test execution report for Amazon Login Automation.\n\n"
                + "Execution Summary:\n"
                + "- Total Test Cases: 10\n"
                + "- Module: Amazon Login (Sign-In, Validation, Forgot Password, Create Account)\n"
                + "- Report Type: Step-by-step Extent Report\n\n"
                + "Detailed report is attached. Please open ExtentReport.html in browser to view each test case with steps.\n\n"
                + "Thanks & Regards,\n"
                + "Vijay Thakur\n"
                + "QA Automation\n"
                + "vijaythakur29@gmail.com");

            MimeBodyPart filePart = new MimeBodyPart();
            filePart.attachFile(new File("test-output/MyReport.html"));

            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(textPart);
            multipart.addBodyPart(filePart);
            msg.setContent(multipart);

            Transport.send(msg);
            System.out.println("REPORT BHEJ DIYA: vijay@gmail.com");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}