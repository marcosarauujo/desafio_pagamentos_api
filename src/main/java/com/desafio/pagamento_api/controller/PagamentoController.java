package com.desafio.pagamento_api.controller;

import com.desafio.pagamento_api.business.PagamentoService;
import com.desafio.pagamento_api.business.dto.in.PagamentoRequestDTO;
import com.desafio.pagamento_api.business.dto.out.PagamentoResponseDTO;
import com.desafio.pagamento_api.infrastructure.enums.StatusPagamentoEnum;
import com.desafio.pagamento_api.infrastructure.security.SecurityConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pagamentos")
@RequiredArgsConstructor
@SecurityRequirement(name = SecurityConfig.SECURITY_SCHEME)
@Tag(name = "Pagamentos", description = "Endpoints para criação, consulta e controle de pagamentos do e-commerce")

public class PagamentoController {
    private final PagamentoService pagamentoService;

    @PostMapping
    @Operation(summary = "Criar pagamento",
            description = "Registra a compra e processa o pagamento no gateway Juntos Se Faz")

    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pagamento criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "502", description = "Erro na integração com o gateway")
    })
    public ResponseEntity<PagamentoResponseDTO> criarPagamento(@RequestBody @Valid PagamentoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pagamentoService.criarPagamento(dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pagamento por ID")

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pagamento encontrado"),
            @ApiResponse(responseCode = "404", description = "Pagamento não encontrado")
    })
    public ResponseEntity<PagamentoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pagamentoService.buscarPorId(id));
    }

    @GetMapping
    @Operation(summary = "Listar pagamentos",
            description = "Lista todos os pagamentos com filtro opcional por status")

    @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    public ResponseEntity<List<PagamentoResponseDTO>> listarPagamentos(
            @RequestParam(required = false) StatusPagamentoEnum status) {
        return ResponseEntity.ok(pagamentoService.listarPagamentos(status));
    }

    @PostMapping("/{id}/aprovar")
    @Operation(summary = "Aprovar pagamento pendente")

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pagamento aprovado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Pagamento não está pendente"),
            @ApiResponse(responseCode = "404", description = "Pagamento não encontrado"),
            @ApiResponse(responseCode = "502", description = "Erro no gateway")
    })
    public ResponseEntity<PagamentoResponseDTO> aprovarPagamento(@PathVariable Long id) {
        return ResponseEntity.ok(pagamentoService.aprovarPagamento(id));
    }

    @PostMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar pagamento pendente")

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pagamento cancelado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Pagamento não está pendente"),
            @ApiResponse(responseCode = "404", description = "Pagamento não encontrado"),
            @ApiResponse(responseCode = "502", description = "Erro no gateway")
    })
    public ResponseEntity<PagamentoResponseDTO> cancelarPagamento(@PathVariable Long id) {
        return ResponseEntity.ok(pagamentoService.cancelarPagamento(id));
    }
}
