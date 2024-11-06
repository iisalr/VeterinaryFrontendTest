package service;

import jakarta.annotation.PostConstruct;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.Properties;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    
    private final String fromEmail = "veterinarialacentral@outlook.com"; // Cambia esto a tu dirección de correo de Outlook
    private final String baseUrl = "http://localhost:8080/VeterinaryFrontendTest"; // Cambia esto a la URL base de tu aplicación

    // Constructor para inicializar el mailSender
    public EmailService() {
        this.mailSender = createJavaMailSender();
    }

    private JavaMailSender createJavaMailSender() {
        JavaMailSenderImpl mailSenderImpl = new JavaMailSenderImpl();
        mailSenderImpl.setHost("smtp.office365.com"); // Host de Outlook
        mailSenderImpl.setPort(587); // Puerto para TLS
        
        /*
        
        PENDIENTE DE FUNCIONAR, ERROR DE AUTENTICACION CON SERVIDOR (POSIBLEMENTE POR SER UNA 
        FUENTE INSEGURA)
        */
        
        mailSenderImpl.setUsername("veterinarialacentral@outlook.com"); // Tu usuario de Outlook
        mailSenderImpl.setPassword("cambioContrasenaLaCentral"); // Tu contraseña de Outlook

        Properties props = mailSenderImpl.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.debug", "true"); // Opcional: habilita el debug para ver información adicional

        return mailSenderImpl;
    }

    @PostConstruct
    public void init() {
        System.out.println("Sender: " + fromEmail);
    }

    public void sendPasswordResetEmail(String to, String resetToken) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            
            // Construir la URL completa de restablecimiento utilizando baseUrl
            String completeResetUrl = baseUrl + "/passwordRestoreConfirm?token=" + resetToken;
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("Reestablecimiento de Contraseña");
            
            String htmlContent = String.format("""
                <html>
                <body>
                    <h2>Reestablecimiento de Contraseña</h2>
                    <p>Has solicitado reestablecer tu contraseña.</p>
                    <p>Haz clic en el siguiente enlace para continuar:</p>
                    <p><a href="%s">Reestablecer Contraseña</a></p>
                    <p>Si no solicitaste este cambio, puedes ignorar este correo.</p>
                    <p>Este enlace expirará en 24 horas.</p>
                </body>
                </html>
                """, completeResetUrl);
            
            helper.setText(htmlContent, true);
            mailSender.send(mimeMessage);
            
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error al enviar el correo", e);
        }
    }
}
