package com.desafio.pagamento_api.fixture;

import com.desafio.pagamento_api.business.dto.out.PagamentoResponseDTO;
import com.desafio.pagamento_api.infrastructure.enums.MetodoPagamentoEnum;
import com.desafio.pagamento_api.infrastructure.enums.StatusPagamentoEnum;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PagamentoResponseDTOFixture {

    public static PagamentoResponseDTO build(Long id,
                                             String nomeProduto,
                                             Integer quantidade,
                                             BigDecimal valor,
                                             String emailCliente,
                                             MetodoPagamentoEnum metodoPagamento,
                                             StatusPagamentoEnum status,
                                             String gatewayPagamentoId,
                                             String pixCode,
                                             LocalDateTime dataCriacao,
                                             LocalDateTime dataAtualizacao) {
        return new PagamentoResponseDTO(id, nomeProduto, quantidade, valor, emailCliente,
                metodoPagamento, status, gatewayPagamentoId, pixCode, dataCriacao, dataAtualizacao);
    }
}
