package cl.nttdata.generatorjwt.apiGeneratorJwt.service.impl;

import cl.nttdata.generatorjwt.apiGeneratorJwt.config.TokenRegistry;
import cl.nttdata.generatorjwt.apiGeneratorJwt.controller.TokenGenerator;
import cl.nttdata.generatorjwt.apiGeneratorJwt.service.TokenValidateService;
import cl.nttdata.generatorjwt.apiGeneratorJwt.to.req.DatosCliente;
import cl.nttdata.generatorjwt.apiGeneratorJwt.to.res.PayLoad;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import java.io.DataInput;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.PSSParameterSpec;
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
    @Value("${spring.security.key.private}")
    private  String PRIVATE_KEY;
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



    public DatosCliente desenriptarMensaje(PayLoad payload) {
        try {
            Signature signature = Signature.getInstance("RSASSA-PSS");
            PSSParameterSpec pssParam = new PSSParameterSpec(
                    "SHA-256",
                    "MGF1",
                    MGF1ParameterSpec.SHA256,
                    32,
                    1
            );
            signature.setParameter(pssParam);
            signature.initVerify(getRSAPublicKey(PUBLIC_KEY));
            byte[] firma = Base64.getUrlDecoder().decode(payload.getSignature());
            boolean esValido = signature.verify(firma);

            if (esValido) {
                return desencriptarBody(payload.getPayload());
            }
        } catch (Exception e) {
            throw new RuntimeException("No se pudo desencriptar el mensaje", e);
        }
        throw new RuntimeException("No se pudo desencriptar el mensaje");
    }
    private DatosCliente desencriptarBody(String payload) {
        try {
            byte[] privateBytes = Base64.getDecoder().decode(PRIVATE_KEY);
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PrivateKey privateKey = keyFactory.generatePrivate(keySpec);

            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.DECRYPT_MODE, privateKey);
            byte[] decrypted = cipher.doFinal(Base64.getUrlDecoder().decode(payload));
            String decryptedString = new String(decrypted, StandardCharsets.UTF_8);
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(decryptedString, DatosCliente.class);
        } catch (Exception e) {
            throw new RuntimeException("Error al desencriptar el payload", e);
        }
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
