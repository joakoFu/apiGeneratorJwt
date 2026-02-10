package cl.nttdata.generatorjwt.apiGeneratorJwt.service.impl;

import cl.nttdata.generatorjwt.apiGeneratorJwt.config.TokenRegistry;
import cl.nttdata.generatorjwt.apiGeneratorJwt.controller.TokenGenerator;
import cl.nttdata.generatorjwt.apiGeneratorJwt.service.TokenGeneratorService;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Service
public class TokenGeneratorServiceImpl implements TokenGeneratorService {
    @Value("${spring.security.key}")
    private String SECRET_KEY;
    @Value("${spring.security.key.private}")
    private String PRIVATE_KEY;
    @Value("${spring.security.time}")
    private long EXPIRATION_TIME;
    @Value("${spring.security.group.app}")
    private  String APP_GROUP;
    @Override
    public String token(String rut) {
        return JWT.create()
                .withSubject(rut)
                .withIssuer(APP_GROUP)
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .sign(Algorithm.HMAC256(SECRET_KEY));
    }

    @Override
    public String privateToken(String rut) throws Exception {
        String jti = UUID.randomUUID().toString();
        TokenRegistry.registrarJti(jti);
        return JWT.create()
                .withSubject(rut)
                .withIssuer(APP_GROUP)
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .withJWTId(jti)
                .sign(Algorithm.RSA256((RSAPublicKey) null, (RSAPrivateKey) getPrivateKeyFromBase64(PRIVATE_KEY)));
    }

    private static PrivateKey getPrivateKeyFromBase64(String base64Key) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return kf.generatePrivate(spec);
    }
}
