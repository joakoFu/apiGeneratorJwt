package cl.nttdata.generatorjwt.apiGeneratorJwt.service;

import cl.nttdata.generatorjwt.apiGeneratorJwt.to.req.DatosCliente;
import cl.nttdata.generatorjwt.apiGeneratorJwt.to.res.PayLoad;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public interface TokenGeneratorService {
    public String token(String rut);
    public String privateToken(String rut) throws Exception;
    public PayLoad generarPayload(DatosCliente datosCliente);
}
