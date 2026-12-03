package br.edu.nassau.asordens.repository;

import br.edu.nassau.asordens.model.InteracaoChamado;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface InteracaoChamadoRepository extends JpaRepository<InteracaoChamado, Long> {
    boolean existsByAutorId(Long autorId);
    List<InteracaoChamado> findByChamadoIdOrderByIdAsc(Long chamadoId);
    List<InteracaoChamado> findByChamadoIdMobileOrderByIdAsc(UUID idMobile);
}
