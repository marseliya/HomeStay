package com.hotel.hotelbooking.service;

import org.springframework.mail.MailParseException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailServ {

    private final JavaMailSender mailSender;

    public void sendEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
            log.info("Email sent to: {}", to);
        } catch (MailParseException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage(), e);
            throw new RuntimeException("Gagal mengirim email: " + e.getMessage());
        }
    }

    public void sendHtmlEmail(String to, String subject, String htmlContent) throws MessagingException {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("HTML email sent to: {}", to);
        } catch (MailParseException e) {
            log.error("Failed to send HTML email to {}: {}", to, e.getMessage(), e);
            throw new RuntimeException("Gagal mengirim email: " + e.getMessage());
        }
    }

    public void sendVerificationEmail(String to, String verificationLink) {
        try {
            String subject = "Verifikasi Akun Homestay Anda";
            String htmlContent = buildVerificationEmailContent(verificationLink);
            
            sendHtmlEmail(to, subject, htmlContent);
            log.info("Email verifikasi berhasil dikirim ke: {}", to);
            
        } catch (Exception e) {
            log.error("Gagal mengirim email verifikasi ke {}: {}", to, e.getMessage(), e);
            throw new RuntimeException("Gagal mengirim email verifikasi: " + e.getMessage());
        }
    }

    private String buildVerificationEmailContent(String verificationLink) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #4CAF50; color: white; padding: 20px; text-align: center; }
                    .content { padding: 20px; background-color: #f9f9f9; }
                    .button { display: inline-block; padding: 12px 24px; background-color: #4CAF50; 
                             color: white; text-decoration: none; border-radius: 4px; }
                    .footer { margin-top: 20px; padding: 20px; background-color: #eee; 
                             text-align: center; font-size: 12px; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>Verifikasi Akun Homestay</h1>
                    </div>
                    <div class="content">
                        <p>Halo!</p>
                        <p>Terima kasih telah mendaftar di layanan homestay kami. Untuk mengaktifkan akun Anda, 
                           silakan klik tombol di bawah ini:</p>
                        <p style="text-align: center;">
                            <a href="%s" class="button">Verifikasi Akun Saya</a>
                        </p>
                        <p>Atau salin dan tempel link berikut di browser Anda:</p>
                        <p style="word-break: break-all; color: #666;">%s</p>
                        <p>Link verifikasi akan kadaluarsa dalam 24 jam.</p>
                        <p>Jika Anda tidak merasa mendaftar, silakan abaikan email ini.</p>
                    </div>
                    <div class="footer">
                        <p>Email ini dikirim secara otomatis, mohon tidak membalas.</p>
                        <p>&copy; 2024 Homestay Service. All rights reserved.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(verificationLink, verificationLink);
    }

    // Method untuk testing tanpa mengirim email sebenarnya
    public void debugSendVerificationEmail(String to, String verificationLink) {
        log.info("=== DEBUG EMAIL ===");
        log.info("To: {}", to);
        log.info("Verification Link: {}", verificationLink);
        log.info("HTML Content: {}", buildVerificationEmailContent(verificationLink));
        log.info("=== END DEBUG ===");
    }
}

