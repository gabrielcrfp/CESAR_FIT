package br.cesarfit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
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
 void fichaConsideraNivelEExigeAprovacaoParaExecucao() {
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

  Registro ficha=operacoes.salvar("ficha","Treino A",0,aluno.id,"",Map.of(
   "series","3",
   "repeticoes","10",
   "descansoSegundos","60"
  ));

  assertThat(ficha.estado).isEqualTo("PENDENTE");
  assertThat(ficha.campos.get("exercicioIds").split(","))
   .contains(exercicioPrescrito.id.toString(),segundoExercicioIniciante.id.toString())
   .doesNotContain(exercicioAvancado.id.toString());
  assertThat(ficha.campos).doesNotContainKey("objetivo");
  assertThat(ficha.detalhe).contains("3 séries × 10 repetições, 60 s");

  assertThatThrownBy(()->registrarExecucao(ficha,exercicioPrescrito))
   .isInstanceOf(IllegalArgumentException.class)
   .hasMessageContaining("precisa estar aprovada");

  operacoes.salvar("aprovar","Aprovar ficha",0,ficha.id,"",Map.of());
  assertThatThrownBy(()->registrarExecucao(ficha,exercicioAvancado))
   .isInstanceOf(IllegalArgumentException.class)
   .hasMessageContaining("não pertence à ficha");

  Registro execucao=registrarExecucao(ficha,exercicioPrescrito);
  assertThat(execucao.referencia).isEqualTo(ficha.id);
  assertThat(execucao.campos).containsEntry("exercicioId",exercicioPrescrito.id.toString())
   .containsEntry("alunoId",aluno.id.toString())
   .containsEntry("repeticoes","10")
   .containsEntry("carga","12.5");
 }

 private Registro registrarExecucao(Registro ficha,Registro exercicio) {
  return operacoes.salvar("execucao","Registrar execução",3,ficha.id,exercicio.id.toString(),Map.of(
   "data",LocalDate.now().toString(),
   "repeticoes","10",
   "carga","12.5",
   "observacoes","Execução controlada"
  ));
 }

 private Registro novo(String tipo,String nome,Long referencia,String detalhe,Map<String,String> campos) {
  Registro registro=new Registro(tipo,nome,0,referencia,"REGISTRADO",detalhe);
  registro.campos.putAll(campos);
  return repo.save(registro);
 }
}
