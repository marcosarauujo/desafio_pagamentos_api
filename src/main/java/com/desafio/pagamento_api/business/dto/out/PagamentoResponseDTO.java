package com.desafio.pagamento_api.business.dto.out;

import com.desafio.pagamento_api.infrastructure.enums.MetodoPagamentoEnum;
import com.desafio.pagamento_api.infrastructure.enums.StatusPagamentoEnum;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode

public class PagamentoResponseDTO {

    private Long id;
    private String nomeProduto;
    private Integer quantidade;
    private BigDecimal valor;
    private String emailCliente;
    private MetodoPagamentoEnum metodoPagamento;
    private StatusPagamentoEnum status;
    private String gatewayPagamentoId;
    private String pixCode;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
}
