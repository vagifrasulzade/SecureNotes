package com.securenotes.crypto;

import com.securenotes.config.AppProperties;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

@Component
@RequiredArgsConstructor
public class AesGcmEncryptor {

    private static final String ALG = "AES/GCM/NoPadding";
    private static final int IV_LEN = 12;
    private static final int TAG_BITS = 128;

    private final AppProperties props;
    private final SecureRandom random = new SecureRandom();
    private SecretKey key;
    private byte keyVersion;

    @PostConstruct
    void init() {
        byte[] raw = Base64.getDecoder().decode(props.getCrypto().getMasterKeyBase64());
        if (raw.length != 32) {
            throw new IllegalStateException(
                    "NOTE_ENC_KEY must be a base64-encoded 32-byte (256-bit) AES key, got " + raw.length + " bytes");
        }
        this.key = new SecretKeySpec(raw, "AES");
        int v = props.getCrypto().getKeyVersion();
        if (v < 1 || v > 127) throw new IllegalStateException("key-version must be 1..127");
        this.keyVersion = (byte) v;
    }

    public String encrypt(String plaintext) {
        if (plaintext == null) return null;
        try {
            byte[] iv = new byte[IV_LEN];
            random.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALG);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            byte[] ct = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            byte[] out = new byte[1 + IV_LEN + ct.length];
            out[0] = keyVersion;
            System.arraycopy(iv, 0, out, 1, IV_LEN);
            System.arraycopy(ct, 0, out, 1 + IV_LEN, ct.length);
            return Base64.getEncoder().encodeToString(out);
        } catch (Exception e) {
            throw new IllegalStateException("Encryption failed", e);
        }
    }

    public String decrypt(String ciphertextB64) {
        if (ciphertextB64 == null) return null;
        try {
            byte[] in = Base64.getDecoder().decode(ciphertextB64);
            if (in.length < 1 + IV_LEN + 16) throw new IllegalStateException("ciphertext too short");
            byte version = in[0];
            if (version != keyVersion) {
                throw new IllegalStateException("Unknown key version: " + version);
            }
            byte[] iv = new byte[IV_LEN];
            System.arraycopy(in, 1, iv, 0, IV_LEN);
            byte[] ct = new byte[in.length - 1 - IV_LEN];
            System.arraycopy(in, 1 + IV_LEN, ct, 0, ct.length);

            Cipher cipher = Cipher.getInstance(ALG);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            byte[] pt = cipher.doFinal(ct);
            return new String(pt, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Decryption failed", e);
        }
    }
}
