package cl.nttdata.generatorjwt.apiGeneratorJwt.service.impl;

import cl.nttdata.generatorjwt.apiGeneratorJwt.config.TokenRegistry;
import cl.nttdata.generatorjwt.apiGeneratorJwt.controller.TokenGenerator;
import cl.nttdata.generatorjwt.apiGeneratorJwt.service.TokenValidateService;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Optional;

@Service
public class TokenValidateServiceImpl implements TokenValidateService {
    @Value("${spring.security.key}")
    private String SECRET_KEY;
    @Value("${spring.security.key.public}")
    private String PUBLIC_KEY;
    @Value("${spring.security.group.app}")
    private  String APP_GROUP;

    @Override
    public String token(String token) {
        Algorithm algorithm = Algorithm.HMAC256(SECRET_KEY);
        return JWT.require(algorithm)
                .withIssuer(APP_GROUP)
                .build()
                .verify(token)
                .getSubject();
    }

    @Override
    public String publicToken(String token)  {

        Algorithm algorithm = Algorithm.RSA256(getRSAPublicKey(PUBLIC_KEY),null);
        DecodedJWT decoded = JWT.require(algorithm)
                .withIssuer(APP_GROUP)
                .build()
                .verify(token)
                ;
        String jti = Optional.ofNullable(decoded.getId())
                .filter(j -> !j.isEmpty())
                .filter(TokenRegistry::consumirJti)
                .orElseThrow(() -> new RuntimeException("El token no contiene jti (one-time use)"));

        return JWT.require(algorithm)
                .withIssuer(APP_GROUP)
                .build()
                .verify(token)
                .getSubject();
    }

    private RSAPublicKey getRSAPublicKey(String base64Key) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64Key);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            PublicKey pk = kf.generatePublic(spec);
            return (RSAPublicKey) pk;
        } catch (Exception e) {
            throw new RuntimeException("No se pudo transformar la clave pública en RSA", e);
        }
    }
}
