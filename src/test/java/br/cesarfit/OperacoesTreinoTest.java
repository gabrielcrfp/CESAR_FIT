package br.cesarfit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(Operacoes.class)
class OperacoesTreinoTest {
 @Autowired Repositorio repo;
 @Autowired Operacoes operacoes;

 @Test
 void fichaConsideraNivelEJaNasceAprovada() {
  Registro aluno=novo("aluno","Alex",null,"",Map.of(
   "nivelTreino","Iniciante"
  ));
  Registro exercicioPrescrito=novo("exercicio","Supino reto",null,"",Map.of(
   "musculo","Peitoral",
   "nivel","Iniciante"
  ));
  Registro segundoExercicioIniciante=novo("exercicio","Agachamento",null,"",Map.of(
   "musculo","Pernas",
   "nivel","Iniciante"
  ));
  Registro exercicioAvancado=novo("exercicio","Levantamento terra",null,"",Map.of(
   "musculo","Costas",
   "nivel","Avançado"
  ));

  assertThatThrownBy(()->operacoes.salvar("aprovar","Aprovar ficha",0,1L,"",Map.of()))
   .isInstanceOf(IllegalArgumentException.class)
   .hasMessageContaining("Operação desconhecida");
  assertThatThrownBy(()->operacoes.salvar("execucao","Registrar execução",3,1L,"1",Map.of()))
   .isInstanceOf(IllegalArgumentException.class)
   .hasMessageContaining("Operação desconhecida");

  assertThatThrownBy(()->operacoes.salvar("ficha","Treino A",0,aluno.id,"",Map.of()))
   .isInstanceOf(IllegalArgumentException.class)
   .hasMessageContaining("Selecione ao menos um exercício");

  Registro ficha=operacoes.salvar("ficha","Treino A",0,aluno.id,"",Map.of(
   "exercicioIds",exercicioPrescrito.id+","+segundoExercicioIniciante.id,
   "series_"+exercicioPrescrito.id,"3",
   "repeticoes_"+exercicioPrescrito.id,"10",
   "descansoSegundos_"+exercicioPrescrito.id,"90",
   "series_"+segundoExercicioIniciante.id,"4",
   "repeticoes_"+segundoExercicioIniciante.id,"8",
   "descansoSegundos_"+segundoExercicioIniciante.id,"120"
  ));

  assertThat(ficha.estado).isEqualTo("APROVADA");
  assertThat(ficha.campos.get("exercicioIds").split(","))
   .contains(exercicioPrescrito.id.toString(),segundoExercicioIniciante.id.toString())
   .doesNotContain(exercicioAvancado.id.toString());
  assertThat(ficha.campos).doesNotContainKey("objetivo");
  assertThat(ficha.detalhe).contains(
   "Supino reto — 3 séries × 10 repetições, 90 s de descanso",
   "Agachamento — 4 séries × 8 repetições, 120 s de descanso"
  );
  assertThatThrownBy(()->operacoes.salvar("ficha","Treino inválido",0,aluno.id,"",Map.of(
   "exercicioIds",exercicioAvancado.id.toString(),
   "series_"+exercicioAvancado.id,"3",
   "repeticoes_"+exercicioAvancado.id,"10",
   "descansoSegundos_"+exercicioAvancado.id,"60"
  )))
   .isInstanceOf(IllegalArgumentException.class)
   .hasMessageContaining("não é compatível com o aluno");

 }

 private Registro novo(String tipo,String nome,Long referencia,String detalhe,Map<String,String> campos) {
  Registro registro=new Registro(tipo,nome,0,referencia,"REGISTRADO",detalhe);
  registro.campos.putAll(campos);
  return repo.save(registro);
 }
}
