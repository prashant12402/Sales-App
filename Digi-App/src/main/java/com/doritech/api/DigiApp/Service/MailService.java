package com.doritech.api.DigiApp.Service;

import java.io.File;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.doritech.api.DigiApp.Repository.EmployeeMasterRepository;
import com.doritech.api.DigiApp.Repository.ParamRepository;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

@Service
public class MailService {
	@Autowired
	EmployeeMasterRepository employeeRepo;
	@Autowired
	JavaMailSender mailSender;
	@Autowired
	ParamRepository paramRepository;

	public static boolean sendOTPToEmail(String subject, String message, String to) {
		boolean f = false;
		String from = "di.internal@digitalsindia.com";
		String password = "uzgrfilbcdemyvmw";
		String host = "smtp.gmail.com";

		Properties properties = System.getProperties();
		properties.put("mail.smtp.host", host);
		properties.put("mail.smtp.port", "465");
		properties.put("mail.smtp.ssl.enable", "true");
		properties.put("mail.smtp.auth", "true");

		Session session = Session.getInstance(properties, new Authenticator() {
			protected PasswordAuthentication getPasswordAuthentication() {
				return new PasswordAuthentication(from, password);
			}
		});

		session.setDebug(true);
		MimeMessage mimeMessage = new MimeMessage(session);

		try {
			mimeMessage.setFrom(new InternetAddress(from));
			mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(to));
			mimeMessage.setSubject(subject);
			mimeMessage.setContent(message, "text/html");
			Transport.send(mimeMessage);
//	        System.out.println("Sent successfully...");
			f = true;
		} catch (MessagingException e) {
			e.printStackTrace();
		}
		return f;
	}

	@Async
	public void sendHtmlEmail(String to, String subject, String htmlBody) throws MessagingException {
		MimeMessage message = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true);
		helper.setFrom("di.internal@digitalsindia.com");
		helper.setTo(to);
		helper.setSubject(subject);
		helper.setText(htmlBody, true);
		mailSender.send(message);
		System.out.println("Email sent to: " + to);
	}

	@Async
	public void sendAttendanceEmailWithAttachment(String to, String subject, String body, File attachment)
			throws MessagingException {
		MimeMessage message = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true);

		helper.setFrom("di.internal@digitalsindia.com");
		helper.setTo(to);
		helper.setSubject(subject);
		helper.setText(body, false); // plain text

		if (attachment != null && attachment.exists()) {
			helper.addAttachment(attachment.getName(), attachment);
		}

		mailSender.send(message);
		System.out.println("📧 Email with attachment sent to: " + to);
	}

}