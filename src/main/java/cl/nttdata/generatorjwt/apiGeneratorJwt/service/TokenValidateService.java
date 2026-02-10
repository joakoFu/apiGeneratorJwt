package cl.nttdata.generatorjwt.apiGeneratorJwt.service;

import java.security.NoSuchAlgorithmException;

public interface TokenValidateService {
    public String token(String token);
    public String publicToken(String token) throws NoSuchAlgorithmException;

}
