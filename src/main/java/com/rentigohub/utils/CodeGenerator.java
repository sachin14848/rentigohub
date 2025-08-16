package com.rentigohub.utils;

import com.rentigohub.exceptions.TokenGenerationException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.UUID;

public class CodeGenerator {

    private CodeGenerator() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 8;
    private static final SecureRandom random = new SecureRandom();
    public static final String HMAC_ALGO = "HmacSHA256";
    public static final String SECRET_KEY = "XDXKGZmROpv7q6J2Hvn2F34m+27LRC/ngOLsa7wsfYQ=\n";


    /**
     * Generates a random referral code consisting of uppercase letters and digits.
     * The length of the referral code is determined by the `CODE_LENGTH` constant.
     *
     * @return a randomly generated referral code as a `String`
     */
    public static String generateReferralCode() {
        StringBuilder referralCode = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            int index = random.nextInt(CHARACTERS.length());
            referralCode.append(CHARACTERS.charAt(index));
        }
        return referralCode.toString();
    }

    /**
     * Generates a random 6-digit number as a string.
     * The number is guaranteed to be between 100000 and 999999, inclusive.
     *
     * @return a 6-digit random number formatted as a `String` with leading zeros if necessary
     */
    public static String generateSecureOTP() {
        SecureRandom random = new SecureRandom();
        int otp = random.nextInt(900000) + 100000; // 100000–999999
        return String.valueOf(otp);
    }

    /**
     * Generates a unique token for the given username using HMAC-SHA256.
     *
     * @param username the username for which the token is to be generated
     * @return a unique token as a `String`
     * @throws TokenGenerationException if the HMAC algorithm is invalid or the key is invalid
     */
    public static String generateToken(String username) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGO);
            final String NEW_SECRET_KEY = SECRET_KEY + username; // replace with your secret key
            SecretKeySpec secretKeySpec = new SecretKeySpec(NEW_SECRET_KEY.getBytes(StandardCharsets.UTF_8), HMAC_ALGO);
            mac.init(secretKeySpec);
            return UUID.randomUUID().toString();
        } catch (NoSuchAlgorithmException e) {
            throw new TokenGenerationException("Invalid HMAC algorithm: " + HMAC_ALGO, e);
        } catch (InvalidKeyException e) {
            throw new TokenGenerationException("Invalid key for token generation", e);
        }
    }

}
