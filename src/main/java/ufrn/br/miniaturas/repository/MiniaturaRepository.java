package ufrn.br.miniaturas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ufrn.br.miniaturas.DTO.MiniaturaForm;
import ufrn.br.miniaturas.domain.Miniatura;

import java.util.List;

@Repository
public interface MiniaturaRepository extends JpaRepository<Miniatura, Long> {
    List<Miniatura> findByIsDeleteIsNull(); //metodo pra listar geral que tá ativo (eu acho que foi redundante chamar isso no service
    // mas acho que é o certo a se fazer {puro achismo} )
}
