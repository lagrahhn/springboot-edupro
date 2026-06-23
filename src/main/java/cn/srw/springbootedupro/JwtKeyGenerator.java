package cn.srw.springbootedupro;

import java.security.SecureRandom;
import java.util.Base64;

public class JwtKeyGenerator {

    public static void main(String[] args) {
        SecureRandom secureRandom = new SecureRandom();
        byte[] key = new byte[32]; // 256位密钥
        secureRandom.nextBytes(key);
        String jwtSecretKey = Base64.getEncoder().encodeToString(key);
        System.out.println("Generated JWT Secret Key: " + jwtSecretKey);
    }
 
}
