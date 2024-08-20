package softwareengineers.kotflix.utils

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Service

@Service
class EmailService @Autowired constructor(private val javaMailSender: JavaMailSender) {

    @Value("\${spring.mail.username}")
    private lateinit var from: String

    fun sendEmail(to: String, subject: String, text: String) {
        val message = SimpleMailMessage()
        message.setFrom(from)
        message.setTo(to)
        message.setSubject(subject)
        message.setText(text)
        javaMailSender.send(message)
    }
    
}
