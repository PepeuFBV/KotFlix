package softwareengineers.kotflix.utils

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

@Configuration
class MailConfig {

    @Bean
    fun javaMailSender(): JavaMailSender {
        val mailSender = JavaMailSenderImpl()
        mailSender.setHost("localhost")
        mailSender.setPort(1025)

        val props = mailSender.getJavaMailProperties()
        props.put("mail.transport.protocol", "smtp")
        props.put("mail.smtp.auth", "false")
        props.put("mail.smtp.starttls.enable", "false")
        props.put("mail.debug", "true")

        return mailSender
    }
}