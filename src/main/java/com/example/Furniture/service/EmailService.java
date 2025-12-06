package com.example.Furniture.service;

import com.example.Furniture.entity.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    public void sendOrderConfirmation(Order order) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());

            // Prepare the evaluation context
            Context ctx = new Context();
            ctx.setVariable("order", order);
            ctx.setVariable("items", order.getItems());

            String htmlContent = templateEngine.process("email/order-confirmation", ctx);

            String to = null;
            if (order.getUser() != null && order.getUser().getEmail() != null) {
                to = order.getUser().getEmail();
            }

            if (to == null || to.isBlank()) {
                log.warn("No recipient email found for order id={}. Skipping email.", order.getId());
                return;
            }

            helper.setTo(to);
            helper.setSubject("Подтверждение заказа №" + order.getId());
            helper.setText(htmlContent, true);
            helper.setFrom("no-reply@furniture.local");

            mailSender.send(message);
            log.info("Order confirmation email sent for order id={}", order.getId());
        } catch (Exception ex) {
            log.error("Failed to send order confirmation email for order id={}: {}", order.getId(), ex.getMessage());
        }
    }
}
