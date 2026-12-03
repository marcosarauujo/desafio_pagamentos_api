package com.desafio.pagamento_api.business.mapper;

import com.desafio.pagamento_api.business.dto.in.UsuarioRequestDTO;
import com.desafio.pagamento_api.business.dto.out.UsuarioResponseDTO;
import com.desafio.pagamento_api.infrastructure.entity.UsuarioEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    @Mapping(target = "id", ignore = true)
    UsuarioEntity toEntity(UsuarioRequestDTO dto);
    UsuarioResponseDTO toResponseDTO(UsuarioEntity entity);
}

