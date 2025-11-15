package nst.siddhi.angelone.util;


import org.apache.commons.codec.binary.Base32;
import org.apache.commons.codec.binary.Hex;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;

public class TOTPUtil {

    private static final int TIME_STEP = 30; // 30 seconds
    private static final int DIGITS = 6;

    /**
     * Generate TOTP token from secret
     */
    public static String generateTOTP(String secret) {
        try {
            long timeCounter = Instant.now().getEpochSecond() / TIME_STEP;
            byte[] secretBytes = Base64.getDecoder().decode(secret);

            byte[] data = ByteBuffer.allocate(8).putLong(timeCounter).array();

            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(secretBytes, "HmacSHA1"));
            byte[] hash = mac.doFinal(data);

            int offset = hash[hash.length - 1] & 0x0F;
            int binary = ((hash[offset] & 0x7F) << 24) |
                    ((hash[offset + 1] & 0xFF) << 16) |
                    ((hash[offset + 2] & 0xFF) << 8) |
                    (hash[offset + 3] & 0xFF);

            int otp = binary % (int) Math.pow(10, DIGITS);

            return String.format("%0" + DIGITS + "d", otp);

        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Failed to generate TOTP", e);
        }
    }

    public static String generateTOTPV2(String secret) {
        try {
            Base32 base32 = new Base32();
            byte[] bytes = base32.decode(secret);
            String hexKey = Hex.encodeHexString(bytes);

            long timeWindow = Instant.now().getEpochSecond() / 30;
            String hexTime = Long.toHexString(timeWindow).toUpperCase();
            while (hexTime.length() < 16) hexTime = "0" + hexTime;

            byte[] msg = Hex.decodeHex(hexTime.toCharArray());
            byte[] k = Hex.decodeHex(hexKey.toCharArray());
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(k, "HmacSHA1"));

            byte[] hash = mac.doFinal(msg);
            int offset = hash[hash.length - 1] & 0xF;
            int binary =
                    ((hash[offset] & 0x7F) << 24) |
                            ((hash[offset + 1] & 0xFF) << 16) |
                            ((hash[offset + 2] & 0xFF) << 8) |
                            (hash[offset + 3] & 0xFF);
            int otp = binary % 1000000;
            return String.format("%06d", otp);
        } catch (GeneralSecurityException | org.apache.commons.codec.DecoderException e) {
            throw new RuntimeException("TOTP generation failed", e);
        }
    }
}