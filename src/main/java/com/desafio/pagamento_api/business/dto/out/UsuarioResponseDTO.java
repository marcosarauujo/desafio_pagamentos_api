package com.desafio.pagamento_api.business.dto.out;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class UsuarioResponseDTO {
    private Long id;
    private String nome;
    private String email;
}
