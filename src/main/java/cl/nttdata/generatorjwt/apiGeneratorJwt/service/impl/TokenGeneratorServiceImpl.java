package cl.nttdata.generatorjwt.apiGeneratorJwt.service.impl;

import cl.nttdata.generatorjwt.apiGeneratorJwt.config.TokenRegistry;
import cl.nttdata.generatorjwt.apiGeneratorJwt.controller.TokenGenerator;
import cl.nttdata.generatorjwt.apiGeneratorJwt.service.TokenGeneratorService;
import cl.nttdata.generatorjwt.apiGeneratorJwt.to.req.DatosCliente;
import cl.nttdata.generatorjwt.apiGeneratorJwt.to.res.PayLoad;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.PSSParameterSpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Service
public class TokenGeneratorServiceImpl implements TokenGeneratorService {
    @Value("${spring.security.key}")
    private String SECRET_KEY;
    @Value("${spring.security.key.private}")
    private  String PRIVATE_KEY;
    @Value("${spring.security.time}")
    private long EXPIRATION_TIME;
    @Value("${spring.security.group.app}")
    private String APP_GROUP;
    @Value("${spring.security.key.public}")
    private String PUBLIC_KEY;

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

    @Override
    public PayLoad generarPayload(DatosCliente datosCliente) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            PayLoad payLoad = PayLoad.builder()
                    .payload(encriptarBody(mapper.writeValueAsString(datosCliente)))
                    .signature(signPs256ToBase64Url(mapper.writeValueAsString(datosCliente)))
                    .build();
            return payLoad;
        } catch (Exception e) {
            System.err.println("Error al generar payload: " + e.getMessage());
            throw new RuntimeException("Error al generar el payload", e);
        }
    }

    private static PrivateKey getPrivateKeyFromBase64(String base64Key) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return kf.generatePrivate(spec);
    }

    public  String signPs256ToBase64Url(String dataToSign) throws Exception {
        Signature sig = Signature.getInstance("RSASSA-PSS");
        PSSParameterSpec pss = new PSSParameterSpec(
                "SHA-256",
                "MGF1",
                MGF1ParameterSpec.SHA256,
                32, // salt length (32 bytes)
                1
        );
        sig.setParameter(pss);
        sig.initSign(getPrivateKeyFromBase64(PRIVATE_KEY));
        //sig.update(dataToSign.getBytes(StandardCharsets.UTF_8));
        byte[] raw = sig.sign();
        return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
    }

    public String encriptarBody(String data) {
        try {
            byte[] publicBytes = Base64.getDecoder().decode(PUBLIC_KEY);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PublicKey publicKey = keyFactory.generatePublic(keySpec);

            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            byte[] encrypted = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(encrypted);
        } catch (Exception e) {
            throw new RuntimeException("Error al encriptar el body", e);
        }
    }

    private Signature signature() {
        try {
            Signature signature = Signature.getInstance("RSASSA-PSS");
            PSSParameterSpec pssParam = new PSSParameterSpec(
                    "SHA-256",
                    "MGF1",
                    MGF1ParameterSpec.SHA256,
                    32, // saltLength = 32 bytes
                    1   // trailerField
            );
            signature.setParameter(pssParam);

            return signature;
        } catch (Exception e) {
            throw new RuntimeException("Error al crear la firma", e);
        }
    }
}


