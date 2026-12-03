package com.desafio.pagamento_api.business.dto.out;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class GatewayPagamentoResponseDTO {

    private String id;
    private String status;
    private String environment;
    private Boolean simulated;

    @JsonProperty("pix_code")
    private String pixCode;
}