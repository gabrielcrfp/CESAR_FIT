package br.cesarfit;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
public interface Repositorio extends JpaRepository<Registro,Long> {
 List<Registro> findByTipoOrderByIdAsc(String tipo);
 List<Registro> findByTipoAndReferenciaOrderByIdAsc(String tipo, Long referencia);
 List<Registro> findByTipoAndReferenciaAndDetalheOrderByIdDesc(String tipo, Long referencia, String detalhe);
 boolean existsByIdAndTipo(Long id, String tipo);
 List<Registro> findByTipoNotIn(Collection<String> tipos);

 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("select r from Registro r where r.id = :id and r.tipo = 'aluno'")
 Optional<Registro> bloquearAluno(@Param("id") Long id);
}
