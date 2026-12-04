package com.desafio.pagamento_api.mapper;

import com.desafio.pagamento_api.business.dto.in.PagamentoRequestDTO;
import com.desafio.pagamento_api.business.dto.out.PagamentoResponseDTO;
import com.desafio.pagamento_api.business.mapper.PagamentoMapper;
import com.desafio.pagamento_api.fixture.PagamentoFixture;
import com.desafio.pagamento_api.fixture.PagamentoRequestDTOFixture;
import com.desafio.pagamento_api.fixture.PagamentoResponseDTOFixture;
import com.desafio.pagamento_api.infrastructure.entity.PagamentoEntity;
import com.desafio.pagamento_api.infrastructure.enums.MetodoPagamentoEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PagamentoMapperTest {

    PagamentoMapper pagamentoMapper;
    PagamentoEntity pagamentoEntity;
    PagamentoRequestDTO pagamentoRequestDTO;
    PagamentoResponseDTO pagamentoResponseDTO;
    List<PagamentoEntity> listaEntity;
    List<PagamentoResponseDTO> listaResponseDTO;
    LocalDateTime dataFixa;

    @BeforeEach
    public void setup() {
        pagamentoMapper = Mappers.getMapper(PagamentoMapper.class);
        dataFixa = LocalDateTime.of(2026, 12, 4, 10, 0);
        pagamentoEntity = PagamentoFixture.build(
                null,
                "Camisa Polo Preta M",
                1,
                new BigDecimal("89.90"),
                "marcos@email.com",
                MetodoPagamentoEnum.PIX,
                null,
                null,
                null,
                null,
                null
        );
        pagamentoRequestDTO = PagamentoRequestDTOFixture.build(
                "Camisa Polo Preta M",
                1,
                new BigDecimal("89.90"),
                "marcos@email.com",
                MetodoPagamentoEnum.PIX
        );
        pagamentoResponseDTO = PagamentoResponseDTOFixture.build(
                null,
                "Camisa Polo Preta M",
                1,
                new BigDecimal("89.90"),
                "marcos@email.com",
                MetodoPagamentoEnum.PIX,
                null,
                null,
                null,
                null,
                null
        );
        listaEntity = Collections.singletonList(pagamentoEntity);
        listaResponseDTO = Collections.singletonList(pagamentoResponseDTO);
    }
    @Test
    void deveConverterParaEntityComSucesso() {
        PagamentoEntity entity = pagamentoMapper.toEntity(pagamentoRequestDTO);
        assertEquals(pagamentoEntity, entity);
    }
    @Test
    void deveConverterParaDTOComSucesso() {
        PagamentoResponseDTO dto = pagamentoMapper.toResponseDTO(pagamentoEntity);
        assertEquals(pagamentoResponseDTO, dto);
    }
    @Test
    void deveConverterParaListaDTOComSucesso() {
        List<PagamentoResponseDTO> dtos = pagamentoMapper.toResponseDTOList(listaEntity);
        assertEquals(listaResponseDTO, dtos);
    }

}
