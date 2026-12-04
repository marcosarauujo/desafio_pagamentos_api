package com.desafio.pagamento_api.infrastructure.repository;

import com.desafio.pagamento_api.infrastructure.entity.PagamentoEntity;
import com.desafio.pagamento_api.infrastructure.enums.StatusPagamentoEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PagamentoRepository extends JpaRepository<PagamentoEntity, Long> {

    List<PagamentoEntity> findByStatus(StatusPagamentoEnum status);
}
