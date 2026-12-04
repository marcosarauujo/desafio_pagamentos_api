package com.desafio.pagamento_api.infrastructure.client;

import com.desafio.pagamento_api.business.dto.in.GatewayPagamentoRequestDTO;
import com.desafio.pagamento_api.business.dto.out.GatewayPagamentoResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "juntosSeFazClient", url = "${gateway.juntosefaz.url}")
public interface JuntosSeFazClient {

    @PostMapping("/payments")
    GatewayPagamentoResponseDTO criarPagamento(
            @RequestHeader("Authorization") String authorization,
            @RequestBody GatewayPagamentoRequestDTO request
    );

    @PostMapping("/payments/{id}/approve")
    GatewayPagamentoResponseDTO aprovarPagamento(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") String id
    );

    @PostMapping("/payments/{id}/cancel")
    GatewayPagamentoResponseDTO cancelarPagamento(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") String id
    );
}
