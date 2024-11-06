package service;

import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;

@Component
public class EncryptionSecurityService {

    // Definir clave y IV directamente en la clase
    private static final String ENCRYPTION_KEY = "Hf8jTj2w9R3p4q5s"; // Debe ser exactamente 16 caracteres
    private static final String ENCRYPTION_IV = "4b6e5v3w8t1u2x6z"; // Debe ser exactamente 16 caracteres

    @PostConstruct
    public void init() {
        System.out.println("Encryption Key: " + ENCRYPTION_KEY);
        System.out.println("Encryption IV: " + ENCRYPTION_IV);
    }

    public String encryptId(int id) {
        try {
            // Inicializar la clave y las especificaciones del IV
            SecretKeySpec secretKey = new SecretKeySpec(ENCRYPTION_KEY.getBytes(StandardCharsets.UTF_8), "AES");
            IvParameterSpec iv = new IvParameterSpec(ENCRYPTION_IV.getBytes(StandardCharsets.UTF_8));

            // Configurar el cifrado para la encriptación
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, iv);

            // Encriptar el ID y codificarlo en Base64
            byte[] encrypted = cipher.doFinal(String.valueOf(id).getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().encodeToString(encrypted);

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println(e);
            throw new RuntimeException("Error while encrypting ID: " + e.getMessage(), e);
        }
    }

    public int decryptId(String encryptedId) {
        try {
            // Inicializar la clave y el IV
            SecretKeySpec secretKey = new SecretKeySpec(ENCRYPTION_KEY.getBytes(StandardCharsets.UTF_8), "AES");
            IvParameterSpec iv = new IvParameterSpec(ENCRYPTION_IV.getBytes(StandardCharsets.UTF_8));

            // Configurar el cifrado para la desencriptación
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
            cipher.init(Cipher.DECRYPT_MODE, secretKey, iv);

            // Decodificar y desencriptar el ID
            byte[] decrypted = cipher.doFinal(Base64.getUrlDecoder().decode(encryptedId));
            return Integer.parseInt(new String(decrypted, StandardCharsets.UTF_8));

        } catch (Exception e) {
            throw new RuntimeException("Error while decrypting ID", e);
        }
    }
}
