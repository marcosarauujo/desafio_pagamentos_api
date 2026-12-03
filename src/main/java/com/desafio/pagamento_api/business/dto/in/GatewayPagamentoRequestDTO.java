package com.desafio.pagamento_api.business.dto.in;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GatewayPagamentoRequestDTO {

    private BigDecimal amount;
    private String currency;
    private String description;
    private String email;
    private String reference;
    private String method;
}
