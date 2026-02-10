package cl.nttdata.generatorjwt.apiGeneratorJwt.service;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public interface TokenGeneratorService {
    public String token(String rut);
    public String privateToken(String rut) throws Exception;
}
