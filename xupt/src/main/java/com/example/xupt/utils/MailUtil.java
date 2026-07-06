// MailUtil.java
package com.example.xupt.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class MailUtil {
    @Autowired
    private JavaMailSender mailSender;

    public void sendVerificationCode(String toEmail, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("3187666929@qq.com");
        message.setTo(toEmail);
        message.setSubject("【系统登录】验证码通知");
        message.setText("您的登录验证码为：" + code + "，有效期5分钟。");
        
        mailSender.send(message);
    }
    // MailUtil.java
    public void sendPasswordResetCode(String toEmail, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("3187666929@qq.com");
        message.setTo(toEmail);
        message.setSubject("【密码重置】验证码通知");
        message.setText("您的密码重置验证码为：" + code + "，有效期5分钟。");
        mailSender.send(message);
    }
}