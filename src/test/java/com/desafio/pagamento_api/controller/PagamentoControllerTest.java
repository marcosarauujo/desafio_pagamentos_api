package com.desafio.pagamento_api.controller;


import com.desafio.pagamento_api.business.dto.in.PagamentoRequestDTO;
import com.desafio.pagamento_api.business.dto.out.PagamentoResponseDTO;
import com.desafio.pagamento_api.business.PagamentoService;
import com.desafio.pagamento_api.fixture.PagamentoRequestDTOFixture;
import com.desafio.pagamento_api.fixture.PagamentoResponseDTOFixture;
import com.desafio.pagamento_api.infrastructure.enums.MetodoPagamentoEnum;
import com.desafio.pagamento_api.infrastructure.enums.StatusPagamentoEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class PagamentoControllerTest {

    @InjectMocks
    PagamentoController pagamentoController;
    @Mock
    PagamentoService pagamentoService;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private String url;
    private String jsonRequest;

    PagamentoRequestDTO pagamentoRequestDTO;
    PagamentoResponseDTO pagamentoResponseDTO;
    List<PagamentoResponseDTO> listaResponseDTO;

    @BeforeEach
    public void setup() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(pagamentoController)
                .alwaysDo(print())
                .build();
        url = "/api/pagamentos";
        LocalDateTime dataFixa = LocalDateTime.of(2026, 12, 4, 10, 0);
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
        listaResponseDTO = Collections.singletonList(pagamentoResponseDTO);
        jsonRequest = objectMapper.writeValueAsString(pagamentoRequestDTO);
    }

    @Test
    void deveCriarPagamentoComSucesso() throws Exception {
        when(pagamentoService.criarPagamento(pagamentoRequestDTO)).thenReturn(pagamentoResponseDTO);

        mockMvc.perform(post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(jsonRequest)
        ).andExpect(status().isCreated());

        verify(pagamentoService).criarPagamento(pagamentoRequestDTO);

        verifyNoMoreInteractions(pagamentoService);
    }

    @Test
    void naoDeveCriarPagamentoQuandoBodyEstiverVazio() throws Exception {

        mockMvc.perform(post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("")
        ).andExpect(status().isBadRequest());

        verifyNoInteractions(pagamentoService);
    }

    @Test
    void deveBuscarPagamentoPorIdComSucesso() throws Exception {
        when(pagamentoService.buscarPorId(1L)).thenReturn(pagamentoResponseDTO);

        mockMvc.perform(get(url + "/{id}", 1L)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk());

        verify(pagamentoService).buscarPorId(1L);

        verifyNoMoreInteractions(pagamentoService);
    }

    @Test
    void deveListarPagamentosComSucesso() throws Exception {
        when(pagamentoService.listarPagamentos(null)).thenReturn(listaResponseDTO);

        mockMvc.perform(get(url)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk());

        verify(pagamentoService).listarPagamentos(null);

        verifyNoMoreInteractions(pagamentoService);
    }

    @Test
    void deveAprovarPagamentoComSucesso() throws Exception {
        when(pagamentoService.aprovarPagamento(1L)).thenReturn(pagamentoResponseDTO);

        mockMvc.perform(post(url + "/{id}/aprovar", 1L)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk());

        verify(pagamentoService).aprovarPagamento(1L);

        verifyNoMoreInteractions(pagamentoService);
    }

    @Test
    void deveCancelarPagamentoComSucesso() throws Exception {
        when(pagamentoService.cancelarPagamento(1L)).thenReturn(pagamentoResponseDTO);

        mockMvc.perform(post(url + "/{id}/cancelar", 1L)
                .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk());

        verify(pagamentoService).cancelarPagamento(1L);

        verifyNoMoreInteractions(pagamentoService);
    }
}
