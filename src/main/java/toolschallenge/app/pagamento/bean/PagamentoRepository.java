package toolschallenge.app.pagamento.bean;

import org.springframework.data.jpa.repository.JpaRepository;
import toolschallenge.app.pagamento.domain.PagamentoEntity;

import java.util.List;

public interface PagamentoRepository extends JpaRepository<PagamentoEntity, String> {
    List<PagamentoEntity> findAllByOrderByRegistroAsc();
}
