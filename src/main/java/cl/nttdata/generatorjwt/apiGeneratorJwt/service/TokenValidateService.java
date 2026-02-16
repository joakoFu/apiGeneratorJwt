package cl.nttdata.generatorjwt.apiGeneratorJwt.service;

import cl.nttdata.generatorjwt.apiGeneratorJwt.to.req.DatosCliente;
import cl.nttdata.generatorjwt.apiGeneratorJwt.to.res.PayLoad;

import java.security.NoSuchAlgorithmException;

public interface TokenValidateService {
    public String token(String token);
    public String publicToken(String token) throws NoSuchAlgorithmException;
    public DatosCliente desenriptarMensaje(PayLoad payload);
}
