package com.mayank.moneymanager.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.Generated;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
   private final JavaMailSender mailSender;
   @Value("${spring.mail.properties.mail.smtp.from}")
   private String fromEmail;

   public void sendEmail(String to, String subject, String body) {
      try {
         SimpleMailMessage message = new SimpleMailMessage();
         message.setFrom(this.fromEmail);
         message.setTo(to);
         message.setSubject(subject);
         message.setText(body);
         this.mailSender.send(message);
      } catch (Exception e) {
         throw new RuntimeException(e.getMessage());
      }
   }

   public void sendEmailWithAttachment(String to, String subject, String body, byte[] attachment, String fileName) throws MessagingException {
      MimeMessage message = this.mailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(message, true);
      helper.setFrom(this.fromEmail);
      helper.setTo(to);
      helper.setSubject(subject);
      helper.setText(body);
      helper.addAttachment(fileName, new ByteArrayResource(attachment));
      this.mailSender.send(message);
   }

   @Generated
   public EmailService(final JavaMailSender mailSender) {
      this.mailSender = mailSender;
   }
}
