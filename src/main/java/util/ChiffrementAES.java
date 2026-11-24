package util;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class ChiffrementAES {

    // Clé secrète de exactement 16 caractères (128 bits)
    private static final String CLE_SECRETE = "VoyaBus2026Cle16";

    public static String chiffrer(String texteClair) {
        if (texteClair == null || texteClair.isEmpty()) return texteClair;
        try {
            SecretKeySpec cle = new SecretKeySpec(CLE_SECRETE.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, cle);
            byte[] chiffre = cipher.doFinal(texteClair.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(chiffre);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du chiffrement AES", e);
        }
    }

    public static String dechiffrer(String texteChiffre) {
        if (texteChiffre == null || texteChiffre.isEmpty()) return texteChiffre;
        try {
            SecretKeySpec cle = new SecretKeySpec(CLE_SECRETE.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, cle);
            byte[] decode = Base64.getDecoder().decode(texteChiffre);
            return new String(cipher.doFinal(decode), StandardCharsets.UTF_8);
        } catch (Exception e) {
            // Si le mot de passe en base n'était pas encore chiffré (ex: ancien compte admin), on le retourne tel quel
            return texteChiffre;
        }
    }
}