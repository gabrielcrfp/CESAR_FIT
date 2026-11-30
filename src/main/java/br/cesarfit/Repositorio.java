package br.cesarfit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface Repositorio extends JpaRepository<Registro,Long>{List<Registro> findByTipoOrderByIdAsc(String tipo);}
