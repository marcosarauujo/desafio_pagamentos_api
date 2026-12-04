package com.desafio.pagamento_api.fixture;

import com.desafio.pagamento_api.business.dto.in.PagamentoRequestDTO;
import com.desafio.pagamento_api.infrastructure.enums.MetodoPagamentoEnum;

import java.math.BigDecimal;

public class PagamentoRequestDTOFixture {

    public static PagamentoRequestDTO build(String nomeProduto,
                                            Integer quantidade,
                                            BigDecimal valor,
                                            String emailCliente,
                                            MetodoPagamentoEnum metodoPagamento) {
        return new PagamentoRequestDTO(nomeProduto, quantidade, valor, emailCliente, metodoPagamento);
    }
}
