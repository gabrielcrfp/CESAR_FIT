package br.cesarfit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(Operacoes.class)
class OperacoesTreinoTest {
 @Autowired Repositorio repo;
 @Autowired Operacoes operacoes;

 Registro aluno;
 Registro instrutor;
 Registro supino;
 Registro agachamento;
 Registro terra;
 final LocalDate hoje=LocalDate.now();

 @BeforeEach
 void preparar() {
  aluno=novo("aluno","Alex",Map.of("nivelTreino","Iniciante"));
  instrutor=operacoes.salvar("instrutor","Carla Souza",0,null,"",Map.of("cref","123456-g/pe","especialidade","Musculação"));
  supino=operacoes.salvar("exercicio","Supino reto",0,null,"Pegada média",Map.of("musculo","Peitoral","nivel","Iniciante"));
  agachamento=operacoes.salvar("exercicio","Agachamento",0,null,"",Map.of("musculo","Quadríceps","nivel","Iniciante"));
  terra=operacoes.salvar("exercicio","Levantamento terra",0,null,"",Map.of("musculo","Costas","nivel","Avançado"));
 }

 @Test
 void fichaNasceVigenteComDivisoesFaixaECarga() {
  Map<String,String> campos=fichaBase();
  exercicio(campos,supino,"A","3","8 a 12","90","20,5","Descer controlado");
  exercicio(campos,agachamento,"B","4","10","120","","");
  campos.put("exercicioIds",supino.id+","+agachamento.id);

  Registro ficha=operacoes.salvar("ficha","Treino Hipertrofia",0,aluno.id,"",campos);

  assertThat(ficha.estado).isEqualTo("VIGENTE");
  assertThat(ficha.campos)
   .containsEntry("instrutorId",instrutor.id.toString())
   .containsEntry("objetivo","Hipertrofia")
   .containsEntry("inicio",hoje.toString())
   .containsEntry("validade",hoje.plusWeeks(8).toString())
   .containsEntry("observacoes","Aquecer 10 min na esteira")
   .containsEntry("divisao_"+supino.id,"A")
   .containsEntry("repeticoes_"+supino.id,"8-12")
   .containsEntry("carga_"+supino.id,"20.5")
   .containsEntry("obs_"+supino.id,"Descer controlado")
   .containsEntry("divisao_"+agachamento.id,"B")
   .doesNotContainKey("carga_"+agachamento.id)
   .doesNotContainKey("justificativaNivel");
  assertThat(ficha.detalhe).contains(
   "A · Supino reto — 3 séries × 8-12 repetições, 90 s de descanso, carga 20.5 kg (Descer controlado)",
   "B · Agachamento — 4 séries × 10 repetições, 120 s de descanso");
 }

 @Test
 void novaFichaSubstituiAVigenteDoAluno() {
  Registro primeira=operacoes.salvar("ficha","Treino 1",0,aluno.id,"",fichaCom(supino));
  Registro segunda=operacoes.salvar("ficha","Treino 2",0,aluno.id,"",fichaCom(agachamento));

  assertThat(repo.findById(primeira.id)).get().extracting(r->r.estado).isEqualTo("SUBSTITUIDA");
  assertThat(segunda.estado).isEqualTo("VIGENTE");
  assertThatThrownBy(()->operacoes.editar(primeira.id,"Treino 1",0,aluno.id,"",fichaCom(supino)))
   .hasMessageContaining("Ficha substituída não pode ser alterada");
 }

 @Test
 void validaVigenciaRepeticoesEDivisao() {
  Map<String,String> semInstrutor=fichaCom(supino);
  semInstrutor.remove("instrutorId");
  assertThatThrownBy(()->operacoes.salvar("ficha","T",0,aluno.id,"",semInstrutor)).hasMessageContaining("Selecione o instrutor");

  Map<String,String> semExercicio=fichaBase();
  assertThatThrownBy(()->operacoes.salvar("ficha","T",0,aluno.id,"",semExercicio)).hasMessageContaining("Selecione ao menos um exercício");

  Map<String,String> validadeAntes=fichaCom(supino);
  validadeAntes.put("validade",hoje.minusDays(1).toString());
  assertThatThrownBy(()->operacoes.salvar("ficha","T",0,aluno.id,"",validadeAntes)).hasMessageContaining("posterior ao início");

  Map<String,String> longa=fichaCom(supino);
  longa.put("validade",hoje.plusDays(181).toString());
  assertThatThrownBy(()->operacoes.salvar("ficha","T",0,aluno.id,"",longa)).hasMessageContaining("no máximo 180 dias");

  Map<String,String> faixaInvertida=fichaCom(supino);
  faixaInvertida.put("repeticoes_"+supino.id,"12-8");
  assertThatThrownBy(()->operacoes.salvar("ficha","T",0,aluno.id,"",faixaInvertida)).hasMessageContaining("segundo número deve ser maior");

  Map<String,String> divisaoInvalida=fichaCom(supino);
  divisaoInvalida.put("divisao_"+supino.id,"Z");
  assertThatThrownBy(()->operacoes.salvar("ficha","T",0,aluno.id,"",divisaoInvalida)).hasMessageContaining("Divisão inválida");

  Map<String,String> semObjetivo=fichaCom(supino);
  semObjetivo.put("objetivo","Ficar forte");
  assertThatThrownBy(()->operacoes.salvar("ficha","T",0,aluno.id,"",semObjetivo)).hasMessageContaining("objetivo");
 }

 @Test
 void duracaoPorSemanasOuIndeterminada() {
  Map<String,String> semanas=fichaCom(supino);
  semanas.put("duracao","12");
  semanas.put("validade","2000-01-01");
  Registro ficha=operacoes.salvar("ficha","T",0,aluno.id,"",semanas);
  assertThat(ficha.campos).containsEntry("duracao","12").containsEntry("validade",hoje.plusWeeks(12).toString());

  Map<String,String> indeterminada=fichaCom(supino);
  indeterminada.put("duracao","INDETERMINADA");
  indeterminada.remove("validade");
  Registro semPrazo=operacoes.editar(ficha.id,"T",0,aluno.id,"",indeterminada);
  assertThat(semPrazo.campos).containsEntry("duracao","INDETERMINADA").doesNotContainKey("validade");
  assertThat(semPrazo.estado).isEqualTo("VIGENTE");

  Map<String,String> invalida=fichaCom(supino);
  invalida.put("duracao","3");
  assertThatThrownBy(()->operacoes.salvar("ficha","T",0,aluno.id,"",invalida)).hasMessageContaining("duração");
 }

 @Test
 void exercicioAcimaDoNivelExigeJustificativa() {
  Map<String,String> campos=fichaCom(terra);
  assertThatThrownBy(()->operacoes.salvar("ficha","T",0,aluno.id,"",campos))
   .hasMessageContaining("não é compatível com o aluno")
   .hasMessageContaining("justificativa");

  campos.put("justificativaNivel","Aluno com experiência prévia, acompanhado pelo instrutor");
  Registro ficha=operacoes.salvar("ficha","T",0,aluno.id,"",campos);
  assertThat(ficha.campos).containsEntry("justificativaNivel","Aluno com experiência prévia, acompanhado pelo instrutor");
 }

 @Test
 void editaFichaEExclui() {
  Registro ficha=operacoes.salvar("ficha","Treino A",0,aluno.id,"",fichaCom(supino));
  Map<String,String> novos=fichaCom(agachamento);
  novos.put("objetivo","Força");
  Registro editada=operacoes.editar(ficha.id,"Treino A2",0,aluno.id,"",novos);
  assertThat(editada.nome).isEqualTo("Treino A2");
  assertThat(editada.campos).containsEntry("objetivo","Força")
   .containsEntry("exercicioIds",agachamento.id.toString())
   .doesNotContainKey("series_"+supino.id);
  assertThatThrownBy(()->operacoes.editar(ficha.id,"Treino A3",0,999L,"",fichaCom(supino)))
   .hasMessageContaining("alterar o aluno");

  operacoes.excluir(supino.id);
  assertThat(repo.findById(supino.id)).isEmpty();
  assertThatThrownBy(()->operacoes.excluir(agachamento.id)).hasMessageContaining("exclusão bloqueada");
  assertThatThrownBy(()->operacoes.excluir(ficha.id)).hasMessageContaining("não pode ser excluída");
  operacoes.salvar("ficha","Treino B",0,aluno.id,"",fichaCom(agachamento));
  operacoes.excluir(ficha.id);
  assertThat(repo.findById(ficha.id)).isEmpty();
 }

 @Test
 void instrutorInativoNaoRecebeNovaFichaMasMantemAsExistentes() {
  Registro ficha=operacoes.salvar("ficha","Treino",0,aluno.id,"",fichaCom(supino));
  operacoes.editar(instrutor.id,"Carla Souza",0,null,"",Map.of("cref","123456-G/PE","situacao","INATIVO"));
  assertThat(repo.findById(instrutor.id)).get().extracting(r->r.estado).isEqualTo("INATIVO");

  assertThat(operacoes.editar(ficha.id,"Treino editado",0,aluno.id,"",fichaCom(supino)).nome).isEqualTo("Treino editado");
  assertThatThrownBy(()->operacoes.salvar("ficha","Outra",0,aluno.id,"",fichaCom(supino)))
   .hasMessageContaining("está inativo");
  assertThatThrownBy(()->operacoes.excluir(instrutor.id))
   .hasMessageContaining("altere a situação para INATIVO");
 }

 @Test
 void instrutorExigeCrefValidoEUnico() {
  assertThat(instrutor.campos).containsEntry("cref","123456-G/PE");
  assertThat(instrutor.estado).isEqualTo("ATIVO");
  assertThatThrownBy(()->operacoes.salvar("instrutor","Outro",0,null,"",Map.of("cref","12345")))
   .hasMessageContaining("formato 000000-G/UF");
  assertThatThrownBy(()->operacoes.salvar("instrutor","Outro",0,null,"",Map.of("cref","123456-g/PE")))
   .hasMessageContaining("CREF já cadastrado");
 }

 @Test
 void exercicioUsaGrupoDaListaEEquipamentoOpcional() {
  assertThatThrownBy(()->operacoes.salvar("exercicio","Crucifixo",0,null,"",Map.of("musculo","peito","nivel","Iniciante")))
   .hasMessageContaining("grupo muscular");
  Registro equipamento=operacoes.salvar("equipamento","Leg press",0,null,"",Map.of("patrimonio","LP-01"));
  Registro legPress=operacoes.salvar("exercicio","Leg press 45°",0,null,"",Map.of(
   "musculo","Quadríceps","nivel","Iniciante","equipamentoId",equipamento.id.toString()));
  assertThat(legPress.campos).containsEntry("equipamentoId",equipamento.id.toString());
  assertThat(supino.detalhe).isEqualTo("Pegada média");
  assertThatThrownBy(()->operacoes.salvar("exercicio"," supino RETO ",0,null,"",Map.of("musculo","Peitoral","nivel","Iniciante")))
   .hasMessageContaining("Já existe um exercício");
  assertThat(operacoes.editar(supino.id,"Supino reto",0,null,"Pegada média",Map.of("musculo","Peitoral","nivel","Iniciante")).nome).isEqualTo("Supino reto");
  assertThatThrownBy(()->operacoes.excluir(equipamento.id)).hasMessageContaining("exclusão bloqueada");
 }

 @Test
 void operacoesAntigasNaoExistemMais() {
  assertThatThrownBy(()->operacoes.salvar("aprovar","Aprovar ficha",0,1L,"",Map.of())).hasMessageContaining("Operação desconhecida");
  assertThatThrownBy(()->operacoes.salvar("execucao","Registrar execução",3,1L,"1",Map.of())).hasMessageContaining("Operação desconhecida");
 }

 private Map<String,String> fichaBase() {
  Map<String,String> campos=new HashMap<>();
  campos.put("instrutorId",instrutor.id.toString());
  campos.put("objetivo","Hipertrofia");
  campos.put("inicio",hoje.toString());
  campos.put("validade",hoje.plusWeeks(8).toString());
  campos.put("observacoes","Aquecer 10 min na esteira");
  return campos;
 }

 private Map<String,String> fichaCom(Registro exercicio) {
  Map<String,String> campos=fichaBase();
  exercicio(campos,exercicio,"A","3","10","60","","");
  campos.put("exercicioIds",exercicio.id.toString());
  return campos;
 }

 private static void exercicio(Map<String,String> campos,Registro exercicio,String divisao,String series,String repeticoes,
   String descanso,String carga,String obs) {
  campos.put("divisao_"+exercicio.id,divisao);
  campos.put("series_"+exercicio.id,series);
  campos.put("repeticoes_"+exercicio.id,repeticoes);
  campos.put("descansoSegundos_"+exercicio.id,descanso);
  campos.put("carga_"+exercicio.id,carga);
  campos.put("obs_"+exercicio.id,obs);
 }

 private Registro novo(String tipo,String nome,Map<String,String> campos) {
  Registro registro=new Registro(tipo,nome,0,null,"REGISTRADO","");
  registro.campos.putAll(campos);
  return repo.save(registro);
 }
}
