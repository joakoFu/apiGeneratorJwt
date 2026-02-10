package cl.nttdata.generatorjwt.apiGeneratorJwt.config;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class TokenRegistry {
    private static final Set<String> validJti = ConcurrentHashMap.newKeySet();

    public static void registrarJti(String jti) {
        validJti.add(jti);
    }

    public static boolean consumirJti(String jti) {
        return validJti.remove(jti); // true si existía y se eliminó, false si ya fue usado o nunca existió
    }
}
