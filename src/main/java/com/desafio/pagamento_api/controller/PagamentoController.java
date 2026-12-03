package com.desafio.pagamento_api.controller;

import com.desafio.pagamento_api.business.PagamentoService;
import com.desafio.pagamento_api.business.dto.in.PagamentoRequestDTO;
import com.desafio.pagamento_api.business.dto.out.PagamentoResponseDTO;
import com.desafio.pagamento_api.infrastructure.enums.StatusPagamentoEnum;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pagamentos")
@RequiredArgsConstructor

public class PagamentoController {
    private final PagamentoService pagamentoService;

    @PostMapping
    public ResponseEntity<PagamentoResponseDTO> criarPagamento(@RequestBody @Valid PagamentoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pagamentoService.criarPagamento(dto));
    }
    @GetMapping("/{id}")
    public ResponseEntity<PagamentoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pagamentoService.buscarPorId(id));
    }
    @GetMapping
    public ResponseEntity<List<PagamentoResponseDTO>> listarPagamentos(
            @RequestParam(required = false) StatusPagamentoEnum status) {
        return ResponseEntity.ok(pagamentoService.listarPagamentos(status));
    }

    @PostMapping("/{id}/aprovar")
    public ResponseEntity<PagamentoResponseDTO> aprovarPagamento(@PathVariable Long id) {
        return ResponseEntity.ok(pagamentoService.aprovarPagamento(id));
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<PagamentoResponseDTO> cancelarPagamento(@PathVariable Long id) {
        return ResponseEntity.ok(pagamentoService.cancelarPagamento(id));
    }
}
