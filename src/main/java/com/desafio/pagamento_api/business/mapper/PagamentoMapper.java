package com.desafio.pagamento_api.business.mapper;

import com.desafio.pagamento_api.business.dto.in.PagamentoRequestDTO;
import com.desafio.pagamento_api.business.dto.out.PagamentoResponseDTO;
import com.desafio.pagamento_api.infrastructure.entity.PagamentoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PagamentoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "gatewayPagamentoId", ignore = true)
    @Mapping(target = "pixCode", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "dataAtualizacao", ignore = true)
    PagamentoEntity toEntity(PagamentoRequestDTO dto);

    PagamentoResponseDTO toResponseDTO(PagamentoEntity entity);

    List<PagamentoResponseDTO> toResponseDTOList(List<PagamentoEntity> entities);
}
