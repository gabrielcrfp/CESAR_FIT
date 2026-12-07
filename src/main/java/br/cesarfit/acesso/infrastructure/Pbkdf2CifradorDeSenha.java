package br.cesarfit.acesso.infrastructure;

import br.cesarfit.acesso.domain.CifradorDeSenha;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.stereotype.Component;

/**
 * Cifra a senha com PBKDF2-HMAC-SHA256 (biblioteca padrão do Java), sal aleatório por senha e
 * 120 mil iterações. Formato guardado: pbkdf2$iteracoes$sal$hash (Base64).
 */
@Component
public class Pbkdf2CifradorDeSenha implements CifradorDeSenha {
    private static final int ITERACOES = 120_000;
    private static final int BITS = 256;
    private final SecureRandom aleatorio = new SecureRandom();

    @Override
    public String cifrar(String senha) {
        byte[] sal = new byte[16];
        aleatorio.nextBytes(sal);
        Base64.Encoder b64 = Base64.getEncoder();
        return "pbkdf2$" + ITERACOES + "$" + b64.encodeToString(sal) + "$" + b64.encodeToString(derivar(senha, sal, ITERACOES));
    }

    @Override
    public boolean confere(String senha, String cifrada) {
        String[] partes = cifrada == null ? new String[0] : cifrada.split("\\$");
        if (partes.length != 4 || !"pbkdf2".equals(partes[0])) return false;
        Base64.Decoder b64 = Base64.getDecoder();
        byte[] esperado = b64.decode(partes[3]);
        byte[] calculado = derivar(senha, b64.decode(partes[2]), Integer.parseInt(partes[1]));
        return MessageDigest.isEqual(esperado, calculado);
    }

    private static byte[] derivar(String senha, byte[] sal, int iteracoes) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), sal, iteracoes, BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 indisponível", e);
        }
    }

}
