package com.desafio.pagamento_api.business;

import com.desafio.pagamento_api.business.dto.in.PagamentoRequestDTO;
import com.desafio.pagamento_api.business.dto.out.GatewayPagamentoResponseDTO;
import com.desafio.pagamento_api.business.dto.out.PagamentoResponseDTO;
import com.desafio.pagamento_api.business.mapper.PagamentoMapper;
import com.desafio.pagamento_api.fixture.PagamentoFixture;
import com.desafio.pagamento_api.fixture.PagamentoRequestDTOFixture;
import com.desafio.pagamento_api.fixture.PagamentoResponseDTOFixture;
import com.desafio.pagamento_api.infrastructure.client.JuntosSeFazClient;
import com.desafio.pagamento_api.infrastructure.entity.PagamentoEntity;
import com.desafio.pagamento_api.infrastructure.enums.MetodoPagamentoEnum;
import com.desafio.pagamento_api.infrastructure.enums.StatusPagamentoEnum;
import com.desafio.pagamento_api.infrastructure.exceptions.IntegracaoGatewayException;
import com.desafio.pagamento_api.infrastructure.exceptions.NegocioException;
import com.desafio.pagamento_api.infrastructure.exceptions.RecursoNaoEncontradoException;
import com.desafio.pagamento_api.infrastructure.repository.PagamentoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PagamentoServiceTest {

    @InjectMocks
    PagamentoService pagamentoService;
    @Mock
    PagamentoRepository pagamentoRepository;
    @Mock
    PagamentoMapper pagamentoMapper;
    @Mock
    JuntosSeFazClient juntosSeFazClient;

    PagamentoEntity pagamentoEntity;
    PagamentoRequestDTO pagamentoRequestDTO;
    PagamentoResponseDTO pagamentoResponseDTO;
    GatewayPagamentoResponseDTO gatewayResponseDTO;
    List<PagamentoEntity> listaEntity;
    List<PagamentoResponseDTO> listaResponseDTO;
    LocalDateTime dataFixa;

    @BeforeEach
    public void setup() {
        ReflectionTestUtils.setField(pagamentoService, "gatewayToken", "token-teste");
        dataFixa = LocalDateTime.of(2026, 12, 4, 10, 0);
        pagamentoEntity = PagamentoFixture.build(
                1L,
                "Camisa Polo Preta M",
                1,
                new BigDecimal("89.90"),
                "marcos@email.com",
                MetodoPagamentoEnum.PIX,
                StatusPagamentoEnum.PENDENTE,
                "payments_123",
                "PIX_SIMULADO",
                dataFixa,
                dataFixa
        );
        pagamentoRequestDTO = PagamentoRequestDTOFixture.build(
                "Camisa Polo Preta M",
                1,
                new BigDecimal("89.90"),
                "marcos@email.com",
                MetodoPagamentoEnum.PIX
        );
        pagamentoResponseDTO = PagamentoResponseDTOFixture.build(
                1L,
                "Camisa Polo Preta M",
                1,
                new BigDecimal("89.90"),
                "marcos@email.com",
                MetodoPagamentoEnum.PIX,
                StatusPagamentoEnum.PENDENTE,
                "payments_123",
                "PIX_SIMULADO",
                dataFixa,
                dataFixa
        );
        gatewayResponseDTO = GatewayPagamentoResponseDTO.builder()
                .id("payments_123")
                .status("pending")
                .pixCode("PIX_SIMULADO")
                .environment("staging")
                .simulated(true)
                .build();
        listaEntity = Collections.singletonList(pagamentoEntity);
        listaResponseDTO = Collections.singletonList(pagamentoResponseDTO);
    }

    @Test
    void deveCriarPagamentoComSucesso() {
        when(pagamentoMapper.toEntity(pagamentoRequestDTO)).thenReturn(pagamentoEntity);
        when(pagamentoRepository.save(pagamentoEntity)).thenReturn(pagamentoEntity);
        when(juntosSeFazClient.criarPagamento(eq("Bearer token-teste"), any())).thenReturn(gatewayResponseDTO);
        when(pagamentoMapper.toResponseDTO(pagamentoEntity)).thenReturn(pagamentoResponseDTO);

        PagamentoResponseDTO resultado = pagamentoService.criarPagamento(pagamentoRequestDTO);
        assertEquals(pagamentoResponseDTO, resultado);

        verify(pagamentoMapper).toEntity(pagamentoRequestDTO);
        verify(pagamentoRepository, times(2)).save(pagamentoEntity);
        verify(juntosSeFazClient).criarPagamento(eq("Bearer token-teste"), any());
        verify(pagamentoMapper).toResponseDTO(pagamentoEntity);

        verifyNoMoreInteractions(pagamentoRepository, pagamentoMapper, juntosSeFazClient);
    }

    @Test
    void deveLancarExcecaoEMarcarErroQuandoGatewayFalharAoCriarPagamento() {
        when(pagamentoMapper.toEntity(pagamentoRequestDTO)).thenReturn(pagamentoEntity);
        when(pagamentoRepository.save(pagamentoEntity)).thenReturn(pagamentoEntity);
        when(juntosSeFazClient.criarPagamento(eq("Bearer token-teste"), any()))
                .thenThrow(new RuntimeException("Gateway fora do ar"));

        IntegracaoGatewayException exception = assertThrows(IntegracaoGatewayException.class, () -> {
            pagamentoService.criarPagamento(pagamentoRequestDTO);
        });

        assertEquals("Falha ao processar pagamento no gateway: Gateway fora do ar", exception.getMessage());
        assertEquals(StatusPagamentoEnum.ERRO, pagamentoEntity.getStatus());

        verify(pagamentoMapper).toEntity(pagamentoRequestDTO);
        verify(pagamentoRepository, times(2)).save(pagamentoEntity);
        verify(juntosSeFazClient).criarPagamento(eq("Bearer token-teste"), any());

        verifyNoMoreInteractions(pagamentoRepository, pagamentoMapper, juntosSeFazClient);
    }

    @Test
    void deveBuscarPagamentoPorIdComSucesso() {
        when(pagamentoRepository.findById(1L)).thenReturn(Optional.of(pagamentoEntity));
        when(pagamentoMapper.toResponseDTO(pagamentoEntity)).thenReturn(pagamentoResponseDTO);

        PagamentoResponseDTO resultado = pagamentoService.buscarPorId(1L);
        assertEquals(pagamentoResponseDTO, resultado);

        verify(pagamentoRepository).findById(1L);
        verify(pagamentoMapper).toResponseDTO(pagamentoEntity);
        verifyNoMoreInteractions(pagamentoRepository, pagamentoMapper);

        verifyNoInteractions(juntosSeFazClient);
    }

    @Test
    void deveLancarExcecaoQuandoBuscarPagamentoPorIdInexistente() {
        when(pagamentoRepository.findById(1L)).thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = assertThrows(RecursoNaoEncontradoException.class, () -> {
            pagamentoService.buscarPorId(1L);
        });
        assertEquals("Pagamento não encontrado com id: 1", exception.getMessage());

        verify(pagamentoRepository).findById(1L);
        verifyNoMoreInteractions(pagamentoRepository);

        verifyNoInteractions(pagamentoMapper, juntosSeFazClient);
    }

    @Test
    void deveListarTodosOsPagamentosQuandoStatusForNulo() {
        when(pagamentoRepository.findAll()).thenReturn(listaEntity);
        when(pagamentoMapper.toResponseDTOList(listaEntity)).thenReturn(listaResponseDTO);

        List<PagamentoResponseDTO> resultado = pagamentoService.listarPagamentos(null);
        assertEquals(listaResponseDTO, resultado);

        verify(pagamentoRepository).findAll();
        verify(pagamentoMapper).toResponseDTOList(listaEntity);

        verifyNoMoreInteractions(pagamentoRepository, pagamentoMapper);
        verifyNoInteractions(juntosSeFazClient);
    }

    @Test
    void deveListarPagamentosFiltradosPorStatus() {
        when(pagamentoRepository.findByStatus(StatusPagamentoEnum.PENDENTE)).thenReturn(listaEntity);
        when(pagamentoMapper.toResponseDTOList(listaEntity)).thenReturn(listaResponseDTO);

        List<PagamentoResponseDTO> resultado = pagamentoService.listarPagamentos(StatusPagamentoEnum.PENDENTE);
        assertEquals(listaResponseDTO, resultado);

        verify(pagamentoRepository).findByStatus(StatusPagamentoEnum.PENDENTE);
        verify(pagamentoMapper).toResponseDTOList(listaEntity);

        verifyNoMoreInteractions(pagamentoRepository, pagamentoMapper);
        verifyNoInteractions(juntosSeFazClient);
    }

    @Test
    void deveAprovarPagamentoComSucesso() {
        when(pagamentoRepository.findById(1L)).thenReturn(Optional.of(pagamentoEntity));
        when(juntosSeFazClient.aprovarPagamento("Bearer token-teste", "payments_123")).thenReturn(gatewayResponseDTO);
        when(pagamentoRepository.save(pagamentoEntity)).thenReturn(pagamentoEntity);
        when(pagamentoMapper.toResponseDTO(pagamentoEntity)).thenReturn(pagamentoResponseDTO);

        PagamentoResponseDTO resultado = pagamentoService.aprovarPagamento(1L);
        assertEquals(pagamentoResponseDTO, resultado);
        assertEquals(StatusPagamentoEnum.APROVADO, pagamentoEntity.getStatus());

        verify(pagamentoRepository).findById(1L);
        verify(juntosSeFazClient).aprovarPagamento("Bearer token-teste", "payments_123");
        verify(pagamentoRepository).save(pagamentoEntity);
        verify(pagamentoMapper).toResponseDTO(pagamentoEntity);

        verifyNoMoreInteractions(pagamentoRepository, pagamentoMapper, juntosSeFazClient);
    }

    @Test
    void deveLancarExcecaoAoAprovarPagamentoInexistente() {
        when(pagamentoRepository.findById(1L)).thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = assertThrows(RecursoNaoEncontradoException.class, () -> {
            pagamentoService.aprovarPagamento(1L);
        });
        assertEquals("Pagamento não encontrado com id: 1", exception.getMessage());

        verify(pagamentoRepository).findById(1L);

        verifyNoMoreInteractions(pagamentoRepository);
        verifyNoInteractions(pagamentoMapper, juntosSeFazClient);
    }

    @Test
    void deveLancarExcecaoAoAprovarPagamentoQueNaoEstaPendente() {
        pagamentoEntity.setStatus(StatusPagamentoEnum.CANCELADO);
        when(pagamentoRepository.findById(1L)).thenReturn(Optional.of(pagamentoEntity));

        NegocioException exception = assertThrows(NegocioException.class, () -> {
            pagamentoService.aprovarPagamento(1L);
        });
        assertEquals("Apenas pagamentos pendentes podem ser aprovados.", exception.getMessage());

        verify(pagamentoRepository).findById(1L);

        verifyNoMoreInteractions(pagamentoRepository);
        verifyNoInteractions(pagamentoMapper, juntosSeFazClient);
    }

    @Test
    void deveCancelarPagamentoComSucesso() {
        when(pagamentoRepository.findById(1L)).thenReturn(Optional.of(pagamentoEntity));
        when(juntosSeFazClient.cancelarPagamento(
                "Bearer token-teste", "payments_123")).thenReturn(gatewayResponseDTO);
        when(pagamentoRepository.save(pagamentoEntity)).thenReturn(pagamentoEntity);
        when(pagamentoMapper.toResponseDTO(pagamentoEntity)).thenReturn(pagamentoResponseDTO);

        PagamentoResponseDTO resultado = pagamentoService.cancelarPagamento(1L);
        assertEquals(pagamentoResponseDTO, resultado);
        assertEquals(StatusPagamentoEnum.CANCELADO, pagamentoEntity.getStatus());

        verify(pagamentoRepository).findById(1L);
        verify(juntosSeFazClient).cancelarPagamento("Bearer token-teste", "payments_123");
        verify(pagamentoRepository).save(pagamentoEntity);
        verify(pagamentoMapper).toResponseDTO(pagamentoEntity);

        verifyNoMoreInteractions(pagamentoRepository, pagamentoMapper, juntosSeFazClient);
    }

    @Test
    void deveLancarExcecaoAoCancelarPagamentoQueNaoEstaPendente() {
        pagamentoEntity.setStatus(StatusPagamentoEnum.APROVADO);
        when(pagamentoRepository.findById(1L)).thenReturn(Optional.of(pagamentoEntity));

        NegocioException exception = assertThrows(NegocioException.class, () -> {
            pagamentoService.cancelarPagamento(1L);
        });
        assertEquals("Apenas pagamentos pendentes podem ser cancelados.", exception.getMessage());

        verify(pagamentoRepository).findById(1L);

        verifyNoMoreInteractions(pagamentoRepository);
        verifyNoInteractions(pagamentoMapper, juntosSeFazClient);
    }

}
