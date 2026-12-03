package com.desafio.pagamento_api.business.dto.in;

import com.desafio.pagamento_api.infrastructure.enums.MetodoPagamentoEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode

public class PagamentoRequestDTO {

    @Schema(example = "Camisa Polo Preta M")
    @NotBlank(message = "O nome do produto é obrigatório")
    private String nomeProduto;

    @Schema(example = "1")
    @NotNull(message = "A quantidade é obrigatória")
    @Min(value = 1, message = "A quantidade mínima é 1")
    private Integer quantidade;

    @Schema(example = "89.90")
    @NotNull(message = "O valor é obrigatório")
    @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
    private BigDecimal valor;

    @Schema(example = "marcos@email.com")
    @NotBlank(message = "O e-mail do cliente é obrigatório")
    @Email(message = "Formato de e-mail inválido")
    private String emailCliente;

    @Schema(example = "PIX")
    @NotNull(message = "O método de pagamento é obrigatório")
    private MetodoPagamentoEnum metodoPagamento;
}
