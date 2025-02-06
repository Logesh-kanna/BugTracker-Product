package com.project.BugTracker.utils;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class MailService {

	@Autowired
	JavaMailSender mailSender;
	@Autowired
	TemplateEngine templateEngine;

	public void sendMail(String to, String subject, String username, String password, String name)
			throws MessagingException {

		Context context = new Context();
		context.setVariable("name", name);
		context.setVariable("username", username);
		context.setVariable("password", password);
		String body = templateEngine.process("MailTemplate", context);
		MimeMessage message = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
		helper.setTo(to);
		helper.setFrom("logeshkannatesting@gmail.com");
		helper.setSubject(subject);
		helper.setText(body, true);
		mailSender.send(message);
	}

}
