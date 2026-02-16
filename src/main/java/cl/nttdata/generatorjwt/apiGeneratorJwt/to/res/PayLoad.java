package cl.nttdata.generatorjwt.apiGeneratorJwt.to.res;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PayLoad {
    @JsonProperty
    String payload;
    @JsonProperty
    String signature;
}
