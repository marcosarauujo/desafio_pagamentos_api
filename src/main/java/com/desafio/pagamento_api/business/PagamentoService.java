package com.desafio.pagamento_api.business;

import com.desafio.pagamento_api.business.dto.in.GatewayPagamentoRequestDTO;
import com.desafio.pagamento_api.business.dto.in.PagamentoRequestDTO;
import com.desafio.pagamento_api.business.dto.out.GatewayPagamentoResponseDTO;
import com.desafio.pagamento_api.business.dto.out.PagamentoResponseDTO;
import com.desafio.pagamento_api.business.mapper.PagamentoMapper;
import com.desafio.pagamento_api.infrastructure.client.JuntosSeFazClient;
import com.desafio.pagamento_api.infrastructure.entity.PagamentoEntity;
import com.desafio.pagamento_api.infrastructure.enums.StatusPagamentoEnum;
import com.desafio.pagamento_api.infrastructure.exceptions.IntegracaoGatewayException;
import com.desafio.pagamento_api.infrastructure.exceptions.NegocioException;
import com.desafio.pagamento_api.infrastructure.exceptions.RecursoNaoEncontradoException;
import com.desafio.pagamento_api.infrastructure.repository.PagamentoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final PagamentoMapper pagamentoMapper;
    private final JuntosSeFazClient juntosSeFazClient;

    @Value("${gateway.juntosefaz.token}")
    private String gatewayToken;

    public PagamentoResponseDTO criarPagamento(PagamentoRequestDTO dto) {
        log.info("Iniciando criação de pagamento. produto={}, valor={}, metodo={}",
                dto.getNomeProduto(), dto.getValor(), dto.getMetodoPagamento());

        PagamentoEntity entity = pagamentoMapper.toEntity(dto);
        entity.setStatus(StatusPagamentoEnum.PENDENTE);
        entity = pagamentoRepository.save(entity);

        GatewayPagamentoRequestDTO gatewayRequest = GatewayPagamentoRequestDTO.builder()
                .amount(entity.getValor())
                .currency("BRL")
                .description(entity.getQuantidade() + "x " + entity.getNomeProduto())
                .email(entity.getEmailCliente())
                .reference("PAGAMENTO-" + entity.getId())
                .method(entity.getMetodoPagamento().name().toLowerCase())
                .build();

        try {
            GatewayPagamentoResponseDTO response = juntosSeFazClient.criarPagamento(
                    "Bearer " + gatewayToken, gatewayRequest);
            entity.setGatewayPagamentoId(response.getId());
            entity.setPixCode(response.getPixCode());
            entity.setStatus(converterStatus(response.getStatus()));
            entity = pagamentoRepository.save(entity);

            log.info("Pagamento processado no gateway. id={}, gatewayId={}, status={}",
                    entity.getId(), entity.getGatewayPagamentoId(), entity.getStatus());

            return pagamentoMapper.toResponseDTO(entity);
        } catch (Exception e) {
            log.error("Falha ao processar pagamento id={} no gateway: {}", entity.getId(), e.getMessage());

            entity.setStatus(StatusPagamentoEnum.ERRO);
            pagamentoRepository.save(entity);
            throw new IntegracaoGatewayException("Falha ao processar pagamento no gateway: " + e.getMessage());
        }
    }

    private StatusPagamentoEnum converterStatus(String statusGateway) {
        if ("approved".equalsIgnoreCase(statusGateway)) return StatusPagamentoEnum.APROVADO;
        if ("declined".equalsIgnoreCase(statusGateway) || "failed".equalsIgnoreCase(statusGateway)) {
            return StatusPagamentoEnum.RECUSADO;
        }
        return StatusPagamentoEnum.PENDENTE;
    }

    public PagamentoResponseDTO buscarPorId(Long id) {
        return pagamentoRepository.findById(id)
                .map(pagamentoMapper::toResponseDTO)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento não encontrado com id: " + id));
    }

    public List<PagamentoResponseDTO> listarPagamentos(StatusPagamentoEnum status) {
        log.info("Listando pagamentos. filtroStatus={}", status);

        List<PagamentoEntity> lista = (status != null)
                ? pagamentoRepository.findByStatus(status)
                : pagamentoRepository.findAll();
        return pagamentoMapper.toResponseDTOList(lista);
    }

    public PagamentoResponseDTO aprovarPagamento(Long id) {
        PagamentoEntity entity = pagamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento não encontrado com id: " + id));

        if (entity.getStatus() != StatusPagamentoEnum.PENDENTE) {
            throw new NegocioException("Apenas pagamentos pendentes podem ser aprovados.");
        }

        try {
            juntosSeFazClient.aprovarPagamento("Bearer " + gatewayToken, entity.getGatewayPagamentoId());
            entity.setStatus(StatusPagamentoEnum.APROVADO);
            log.info("Pagamento id={} aprovado com sucesso", id);
            return pagamentoMapper.toResponseDTO(pagamentoRepository.save(entity));
        } catch (Exception e) {
            log.error("Erro ao aprovar pagamento id={} no gateway: {}", id, e.getMessage());
            throw new IntegracaoGatewayException("Falha ao aprovar pagamento no gateway: " + e.getMessage());
        }
    }

    public PagamentoResponseDTO cancelarPagamento(Long id) {
        PagamentoEntity entity = pagamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento não encontrado com id: " + id));
        if (entity.getStatus() != StatusPagamentoEnum.PENDENTE) {
            throw new NegocioException("Apenas pagamentos pendentes podem ser cancelados.");
        }
        try {
            juntosSeFazClient.cancelarPagamento("Bearer " + gatewayToken, entity.getGatewayPagamentoId());
            entity.setStatus(StatusPagamentoEnum.CANCELADO);
            log.info("Pagamento id={} cancelado com sucesso", id);
            return pagamentoMapper.toResponseDTO(pagamentoRepository.save(entity));
        } catch (Exception e) {
            log.error("Erro ao cancelar pagamento id={} no gateway: {}", id, e.getMessage());
            throw new IntegracaoGatewayException("Falha ao cancelar pagamento no gateway: " + e.getMessage());
        }
    }

}

