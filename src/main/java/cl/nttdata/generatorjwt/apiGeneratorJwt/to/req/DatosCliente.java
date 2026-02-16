package cl.nttdata.generatorjwt.apiGeneratorJwt.to.req;

import lombok.Data;

import java.io.Serializable;
@Data
public class DatosCliente implements Serializable {
    String nombre;
    String apellido;
    String rut;
    String numeroCuenta;
    String mail;
}
