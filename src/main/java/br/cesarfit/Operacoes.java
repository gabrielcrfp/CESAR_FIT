package br.cesarfit;
import java.util.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.text.Normalizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service public class Operacoes {
 final Repositorio repo; public Operacoes(Repositorio r){repo=r;}
 static final Set<String> SIMPLES=Set.of("aluno","plano","cupom","despesa","modalidade","sala","exercicio","avaliacao","feedback","equipamento","defeito");
 Registro obter(Long id,String tipo){if(id==null)throw new IllegalArgumentException("Informe a referência");return repo.findById(id).filter(r->tipo.equals(r.tipo)).orElseThrow(()->new IllegalArgumentException("Referência inválida: "+tipo));}
 Registro criar(String t,String n,double v,Long ref,String e,String d){return repo.save(new Registro(t,n,v,ref,e,d));}
 static String campo(Map<String,String> c,String k){return Objects.toString(c.get(k),"").trim();}
 private static void inteiroPositivo(String valor,String erro){
  try{if(Integer.parseInt(valor)>0)return;}catch(NumberFormatException ignored){}
  throw new IllegalArgumentException(erro);
 }
 private static void inteiroPositivoOuZero(String valor,String erro){
  try{if(Integer.parseInt(valor)>=0)return;}catch(NumberFormatException ignored){}
  throw new IllegalArgumentException(erro);
 }
 private static void validarDataExecucao(String valor){
  try{
   if(LocalDate.parse(valor).isAfter(LocalDate.now()))throw new IllegalArgumentException("A data da execução não pode estar no futuro");
  }catch(DateTimeParseException e){throw new IllegalArgumentException("Informe uma data válida para a execução");}
 }
 private static void validarCarga(String valor){
  if(valor.isBlank())return;
  try{double carga=Double.parseDouble(valor);if(Double.isFinite(carga)&&carga>=0)return;}catch(NumberFormatException ignored){}
  throw new IllegalArgumentException("A carga deve ser um número igual ou maior que zero");
 }
 private static boolean nivelValido(String nivel){return Set.of("iniciante","intermediario","avancado").contains(normalizarTexto(nivel));}
 private static int indiceNivel(String nivel){
  return switch(normalizarTexto(nivel)){
   case "iniciante", "" -> 0;
   case "intermediario" -> 1;
   case "avancado" -> 2;
   default -> -1;
  };
 }
 private static String normalizarTexto(String texto){
  return Normalizer.normalize(Objects.toString(texto,""),Normalizer.Form.NFD)
   .replaceAll("\\p{M}","").trim().toLowerCase(Locale.ROOT);
 }
 private static List<Long> exercicioIds(Map<String,String> campos){
  String valor=campo(campos,"exercicioIds");
  if(valor.isBlank())throw new IllegalArgumentException("Selecione ao menos um exercício para a ficha");
  LinkedHashSet<Long> ids=new LinkedHashSet<>();
  try{
   for(String parte:valor.split(",")){
    long id=Long.parseLong(parte.trim());
    if(id<=0||!ids.add(id))throw new IllegalArgumentException("A seleção de exercícios da ficha é inválida");
   }
  }catch(NumberFormatException e){
   throw new IllegalArgumentException("A seleção de exercícios da ficha é inválida");
  }
  if(ids.size()>10)throw new IllegalArgumentException("Selecione no máximo 10 exercícios por ficha");
  return List.copyOf(ids);
 }
 static String normalizarCpf(String informado) {
  if (!informado.matches("[0-9]{3}[.]?[0-9]{3}[.]?[0-9]{3}-?[0-9]{2}")) {
   throw new IllegalArgumentException("Informe o CPF com 11 dígitos ou no formato 000.000.000-00");
  }
  String cpf = informado.replace(".", "").replace("-", "");
  if (!cpfValido(cpf)) throw new IllegalArgumentException("CPF inválido");
  return cpf;
 }

 static boolean cpfValido(String cpf){if(!cpf.matches("[0-9]{11}")||cpf.chars().distinct().count()==1)return false;for(int n=9;n<=10;n++){int soma=0;for(int j=0;j<n;j++)soma+=(cpf.charAt(j)-'0')*(n+1-j);int d=11-soma%11;if(d>=10)d=0;if(d!=cpf.charAt(n)-'0')return false;}return true;}
 void validar(String t,String n,double v,Map<String,String> c,Long id){
  if(n==null||n.isBlank()||!Double.isFinite(v)||v<0)throw new IllegalArgumentException("Dados inválidos");
  if(t.equals("aluno")){
   String cpf=normalizarCpf(campo(c,"cpf"));c.put("cpf",cpf);validarContatoENascimento(c);
   if(repo.findByTipoOrderByIdAsc(t).stream().anyMatch(x->!Objects.equals(x.id,id)&&cpf.equals(x.campos.get("cpf"))))throw new IllegalArgumentException("CPF já cadastrado");
   if(!campo(c,"nivelTreino").isBlank()&&!nivelValido(campo(c,"nivelTreino")))throw new IllegalArgumentException("Selecione um nível de treino válido");
  }
  if(t.equals("plano"))validarPlano(v,campo(c,"duracao"));
  if(t.equals("cupom")&&(v<=0||v>100))throw new IllegalArgumentException("Desconto entre 0 e 100");
  if(t.equals("exercicio")){
   if(campo(c,"musculo").isBlank())throw new IllegalArgumentException("Informe o grupo muscular");
   if(!nivelValido(campo(c,"nivel")))throw new IllegalArgumentException("Selecione um nível válido para o exercício");
  }
  if(t.equals("ficha")){
   for(Long exercicioId:exercicioIds(c)){
    inteiroPositivo(campo(c,"series_"+exercicioId),"Informe as séries de cada exercício");
    inteiroPositivo(campo(c,"repeticoes_"+exercicioId),"Informe as repetições de cada exercício");
    inteiroPositivoOuZero(campo(c,"descansoSegundos_"+exercicioId),"Informe o descanso de cada exercício");
   }
  }
  if(t.equals("execucao")){
   inteiroPositivo(campo(c,"repeticoes"),"Informe a quantidade de repetições realizadas");
   validarDataExecucao(campo(c,"data"));
  }
 }
 @Transactional public synchronized Registro salvar(String t,String n,double v,Long ref,String acao,Map<String,String> campos){
  Map<String,String> c=new HashMap<>(campos==null?Map.of():campos);
  validar(t,n,v,c,null);
  if(t.equals("execucao")&&(acao==null||acao.isBlank()))throw new IllegalArgumentException("Selecione o exercício realizado");
  if(t.equals("plano"))c.remove("permiteConvidados");
  Registro r=executar(t,n,v,ref,acao,c);
  if(!Set.of("cancelar","aprovar","concluir","cancelarMatricula").contains(t)){
   c.forEach(r.campos::putIfAbsent);
   if(t.equals("aluno"))r.estado=campo(c,"situacao");
   if(t.equals("equipamento"))r.estado="DISPONIVEL";
   repo.save(r);
  }
  return r;
 }
 @Transactional public synchronized Registro editar(Long id,String n,double v,Long ref,String acao,Map<String,String> campos){
  Registro r=repo.findById(id).orElseThrow(()->new IllegalArgumentException("Registro inexistente"));
  if(!SIMPLES.contains(r.tipo))throw new IllegalArgumentException("Use a operação específica para alterar este registro");
  Map<String,String> c=new HashMap<>(campos==null?Map.of():campos);
  validar(r.tipo,n,v,c,id);
  if(!Objects.equals(ref,r.referencia))throw new IllegalArgumentException("Não é permitido alterar o vínculo original");
  r.nome=n;r.valor=v;r.detalhe=acao;
  if(r.tipo.equals("aluno")&&r.campos.containsKey("rg"))c.putIfAbsent("rg",r.campos.get("rg"));
  if(r.tipo.equals("aluno")&&r.campos.containsKey("restricoes"))c.putIfAbsent("restricoes",r.campos.get("restricoes"));
  if(r.tipo.equals("exercicio")&&r.campos.containsKey("restricoes"))c.putIfAbsent("restricoes",r.campos.get("restricoes"));
  if(r.tipo.equals("plano")){
   c.remove("permiteConvidados");
   if(r.campos.containsKey("permiteConvidados"))c.put("permiteConvidados",r.campos.get("permiteConvidados"));
  }
  r.campos.clear();r.campos.putAll(c);
  if(r.tipo.equals("aluno"))r.estado=campo(c,"situacao");
  return repo.save(r);
 }
 @Transactional public synchronized void excluir(Long id){Registro r=repo.findById(id).orElseThrow(()->new IllegalArgumentException("Registro inexistente"));if(!SIMPLES.contains(r.tipo))throw new IllegalArgumentException("Histórico de operações não pode ser excluído");if(repo.findAll().stream().anyMatch(x->!Objects.equals(x.id,id)&&(Objects.equals(x.referencia,id)||Objects.equals(x.campos.get("planoId"),String.valueOf(id))||Objects.equals(x.campos.get("exercicioId"),String.valueOf(id))||Arrays.asList(x.campos.getOrDefault("exercicioIds","").split(",")).contains(String.valueOf(id))||(x.tipo.equals("reserva")&&Objects.equals(x.detalhe,String.valueOf(id)))||(x.tipo.equals("meta")&&x.detalhe!=null&&x.detalhe.startsWith(id+"|")))))throw new IllegalArgumentException("Registro vinculado ao histórico; exclusão bloqueada");repo.delete(r);}
 private void validarContatoENascimento(Map<String,String> campos) {
  String email = campo(campos,"email");
  if (email.isBlank() || !email.contains("@")) throw new IllegalArgumentException("Informe um e-mail válido");
  if (campo(campos,"telefone").isBlank()) throw new IllegalArgumentException("Informe o telefone");
  try {
   if (LocalDate.parse(campo(campos,"nascimento")).isAfter(LocalDate.now())) {
    throw new IllegalArgumentException("A data de nascimento não pode estar no futuro");
   }
  } catch (DateTimeParseException e) {
   throw new IllegalArgumentException("Informe uma data de nascimento válida");
  }
 }

 private void validarPlano(double preco, String duracao) {
  if (preco <= 0) throw new IllegalArgumentException("Informe uma mensalidade maior que zero");
  try {
   if (Integer.parseInt(duracao) > 0) return;
  } catch (NumberFormatException e) {
   throw new IllegalArgumentException("Informe a duração em dias inteiros, por exemplo 30");
  }
  throw new IllegalArgumentException("Informe uma duração de pelo menos 1 dia");
 }

 public record CadastroAluno(Registro aluno, List<Registro> matriculas) {}

 @Transactional
 public synchronized CadastroAluno cadastrarAluno(Long id, String nome, Map<String,String> campos, Long planoId) {
  Registro aluno;
  if (id == null) {
   aluno = salvar("aluno", nome, 0, null, "", campos);
  } else {
   Registro anterior = obter(id, "aluno");
   aluno = editar(id, nome, anterior.valor, anterior.referencia, anterior.detalhe, campos);
  }
  if (planoId != null) {
   matricular(aluno.id, planoId.toString());
  }
  List<Registro> historico = repo.findByTipoOrderByIdAsc("matricula").stream()
    .filter(matricula -> aluno.id.equals(matricula.referencia))
    .toList();
  return new CadastroAluno(aluno, historico);
 }

 private static final int LIMITE_VISITAS_MENSAL = 5;
 private static final ZoneId ZONA_VISITAS = ZoneId.of("America/Fortaleza");

 public record Convidado(Long id, String nome) {}
 public record VisitaConvidado(String convidado, String registradaEm) {}
 public record ConvidadosAluno(boolean habilitado, List<Convidado> convidados,
     String mesReferencia, int limiteMensal, List<VisitaConvidado> visitas) {}

 @Transactional(readOnly = true)
 public ConvidadosAluno consultarConvidados(Long alunoId) {
  return listarConvidados(obter(alunoId, "aluno"));
 }

 @Transactional
 public synchronized ConvidadosAluno salvarConvidado(Long alunoId, Long convidadoId, String nome) {
  Registro aluno = bloquearAlunoParaConvidados(alunoId);
  if (!podeGerenciarConvidados(aluno)) {
   throw new IllegalArgumentException("É necessário ter uma matrícula Premium vigente para incluir ou editar convidados");
  }
  String nomeConvidado = Objects.toString(nome, "").strip();
  if (nomeConvidado.isEmpty() || nomeConvidado.length() > 255) {
   throw new IllegalArgumentException("Informe o nome do convidado com até 255 caracteres");
  }

  if (convidadoId == null) {
   criar("convidado", nomeConvidado, 0, alunoId, "REGISTRADO", "");
  } else {
   Registro convidado = obterConvidado(alunoId, convidadoId);
   convidado.nome = nomeConvidado;
  }
  return listarConvidados(aluno);
 }

 @Transactional
 public synchronized ConvidadosAluno excluirConvidado(Long alunoId, Long convidadoId) {
  Registro aluno = bloquearAlunoParaConvidados(alunoId);
  repo.delete(obterConvidado(alunoId, convidadoId));
  return listarConvidados(aluno);
 }

 @Transactional
 public ConvidadosAluno registrarVisitaConvidado(Long alunoId, Long convidadoId) {
  Registro aluno = bloquearAlunoParaConvidados(alunoId);
  Registro convidado = obterConvidado(alunoId, convidadoId);
  if (!podeGerenciarConvidados(aluno)) {
   throw new IllegalArgumentException("É necessário ter uma matrícula Premium vigente para registrar visitas");
  }

  Instant agora = Instant.now();
  YearMonth mes = YearMonth.from(agora.atZone(ZONA_VISITAS));
  if (visitasDoMes(alunoId, mes).size() >= LIMITE_VISITAS_MENSAL) {
   throw new IllegalArgumentException("O aluno já usou as cinco visitas deste mês");
  }

  Registro visita = criar("visitaConvidado", convidado.nome, 0, alunoId, "REGISTRADA", mes.toString());
  visita.campos.put("registradaEm", agora.toString());
  visita.campos.put("convidadoId", convidadoId.toString());
  return listarConvidados(aluno, mes);
 }

 private Registro bloquearAlunoParaConvidados(Long alunoId) {
  return repo.bloquearAluno(alunoId)
      .orElseThrow(() -> new IllegalArgumentException("Referência inválida: aluno"));
 }

 private Registro obterConvidado(Long alunoId, Long convidadoId) {
  Registro convidado = obter(convidadoId, "convidado");
  if (!alunoId.equals(convidado.referencia)) {
   throw new IllegalArgumentException("Convidado não encontrado neste cadastro");
  }
  return convidado;
 }

 private ConvidadosAluno listarConvidados(Registro aluno) {
  return listarConvidados(aluno, YearMonth.now(ZONA_VISITAS));
 }

 private ConvidadosAluno listarConvidados(Registro aluno, YearMonth mes) {
  List<Convidado> convidados = repo.findByTipoAndReferenciaOrderByIdAsc("convidado", aluno.id)
      .stream().map(registro -> new Convidado(registro.id, registro.nome)).toList();
  List<VisitaConvidado> visitas = visitasDoMes(aluno.id, mes).stream()
      .map(registro -> new VisitaConvidado(registro.nome, registro.campos.get("registradaEm"))).toList();
  return new ConvidadosAluno(podeGerenciarConvidados(aluno), convidados, mes.toString(), LIMITE_VISITAS_MENSAL, visitas);
 }

 private List<Registro> visitasDoMes(Long alunoId, YearMonth mes) {
  return repo.findByTipoAndReferenciaAndDetalheOrderByIdDesc("visitaConvidado", alunoId, mes.toString());
 }

 private boolean podeGerenciarConvidados(Registro aluno) {
  if ("INATIVO".equals(aluno.estado)) return false;
  LocalDate hoje = LocalDate.now();
  return repo.findByTipoAndReferenciaOrderByIdAsc("matricula", aluno.id).stream()
      .filter(matricula -> matriculaVigente(matricula, hoje))
      .anyMatch(this::planoComBeneficioDeConvidados);
 }

 private boolean planoComBeneficioDeConvidados(Registro matricula) {
  String planoId = matricula.campos.get("planoId");
  if (planoId == null) return false;
  try {
   return repo.findById(Long.valueOf(planoId))
       .filter(plano -> "plano".equals(plano.tipo))
       .map(plano -> "true".equals(plano.campos.get("permiteConvidados")))
       .orElse(false);
  } catch (NumberFormatException e) {
   return false;
  }
 }

 Registro matricular(Long alunoId, String planoId) {
  Registro aluno = obter(alunoId, "aluno");
  Registro plano = obter(Long.valueOf(planoId), "plano");
  if ("INATIVO".equals(aluno.estado)) throw new IllegalArgumentException("Aluno inativo");

  LocalDate hoje = LocalDate.now();
  LocalDate inicio = hoje;
  for (Registro anterior : repo.findByTipoOrderByIdAsc("matricula")) {
   if (!Objects.equals(anterior.referencia, alunoId) || !"ATIVA".equals(anterior.estado)) continue;
   if (matriculaVigente(anterior, hoje)) {
    anterior.estado = "RENOVADA";
    LocalDate fimAnterior = fimMatricula(anterior);
    if (fimAnterior != null && fimAnterior.isAfter(inicio)) inicio = fimAnterior;
   } else {
    anterior.estado = "VENCIDA";
   }
  }

  int duracao = Integer.parseInt(plano.campos.getOrDefault("duracao", "30"));
  LocalDate fim = inicio.plusDays(duracao);
  Registro nova = criar("matricula", aluno.nome, plano.valor, alunoId, "ATIVA",
    "Plano " + plano.nome + " até " + fim);
  nova.campos.put("planoId", plano.id.toString());
  nova.campos.put("dataCadastro", hoje.toString());
  nova.campos.put("vigenciaAte", fim.toString());
  return nova;
 }

 boolean matriculaVigente(Registro matricula, LocalDate hoje) {
  if (!"ATIVA".equals(matricula.estado)) return false;
  LocalDate fim = fimMatricula(matricula);
  return fim == null || !hoje.isAfter(fim);
 }

 LocalDate fimMatricula(Registro matricula) {
  String fim = matricula.campos.get("vigenciaAte");
  if (fim == null && matricula.detalhe != null && matricula.detalhe.length() >= 10) {
   fim = matricula.detalhe.substring(matricula.detalhe.length() - 10);
  }
  try {
   return fim == null ? null : LocalDate.parse(fim);
  } catch (DateTimeParseException e) {
   return null;
  }
 }

 @Transactional public synchronized Registro executar(String t,String n,double v,Long ref,String acao,Map<String,String> campos){
 if(n==null||n.isBlank()||!Double.isFinite(v)||v<0)throw new IllegalArgumentException("Nome e valor válido são obrigatórios");
 if(SIMPLES.contains(t)){if(t.equals("defeito"))obter(ref,"equipamento"); if(Set.of("avaliacao","feedback").contains(t))obter(ref,"aluno");return criar(t,n,v,ref,"REGISTRADO",acao);}
 switch(t){
 case "matricula": return matricular(ref, acao);
 case "cancelarMatricula": {
  Registro matricula = obter(ref, "matricula");
  if (!matriculaVigente(matricula, LocalDate.now())) {
   throw new IllegalArgumentException("Somente matrículas vigentes podem ser canceladas");
  }
  matricula.estado = "CANCELADA";
  return repo.save(matricula);
 }
 case "divida": {obter(ref,"aluno");if(v<=0)throw new IllegalArgumentException("Valor positivo obrigatório");return criar(t,n,v*1.02,ref,"PENDENTE","Multa de 2% aplicada");}
 case "negociacao": {Registro d=obter(ref,"divida");if(d.estado.equals("QUITADA")||v<=0||v>20||acao==null||acao.isBlank())throw new IllegalArgumentException("Desconto entre 0 e 20% e justificativa obrigatórios");if(repo.findByTipoOrderByIdAsc(t).stream().anyMatch(x->Objects.equals(x.referencia,ref)))throw new IllegalArgumentException("Dívida já negociada");double anterior=d.valor;d.valor=Math.round(anterior*(1-v/100)*100)/100.0;repo.save(d);return criar(t,n,anterior-d.valor,ref,"REGISTRADO",acao+" | Saldo: "+d.valor);}
 case "pagamento": {Registro d=obter(ref,"divida");if(v<=0||v>d.valor||d.estado.equals("QUITADA"))throw new IllegalArgumentException("Pagamento inválido");d.valor=Math.round((d.valor-v)*100)/100.0;d.estado=d.valor==0?"QUITADA":"PARCIAL";repo.save(d);return criar(t,n,v,ref,"REGISTRADO","Saldo: "+d.valor);}
 case "aula": {obter(ref,"modalidade");if(v<1||v!=Math.floor(v))throw new IllegalArgumentException("Capacidade inteira positiva");return criar(t,n,v,ref,"ABERTA",acao);}
 case "reserva": {Registro aula=obter(ref,"aula");Registro aluno=obter(Long.valueOf(acao),"aluno");LocalDate hoje=LocalDate.now(); boolean ativo=!"INATIVO".equals(aluno.estado)&&repo.findByTipoOrderByIdAsc("matricula").stream().anyMatch(m->Objects.equals(m.referencia,aluno.id)&&matriculaVigente(m,hoje));if(!ativo)throw new IllegalArgumentException("Aluno sem matrícula ativa");var rs=repo.findByTipoOrderByIdAsc(t);if(rs.stream().anyMatch(r->Objects.equals(r.referencia,ref)&&Objects.equals(r.detalhe,String.valueOf(aluno.id))&&!r.estado.equals("CANCELADA")))throw new IllegalArgumentException("Reserva duplicada");long ocupadas=rs.stream().filter(r->Objects.equals(r.referencia,ref)&&r.estado.equals("CONFIRMADA")).count();return criar(t,aluno.nome,0,ref,ocupadas<aula.valor?"CONFIRMADA":"FILA",String.valueOf(aluno.id));}
 case "cancelar": {Registro r=obter(ref,"reserva");if(r.estado.equals("CANCELADA"))throw new IllegalArgumentException("Reserva já cancelada");boolean vaga=r.estado.equals("CONFIRMADA");r.estado="CANCELADA";repo.save(r);if(vaga)repo.findByTipoOrderByIdAsc("reserva").stream().filter(x->Objects.equals(x.referencia,r.referencia)&&x.estado.equals("FILA")).findFirst().ifPresent(x->{x.estado="CONFIRMADA";repo.save(x);});return r;}
 case "ficha": {
  Registro aluno=obter(ref,"aluno");
  String nivelAluno=campo(aluno.campos,"nivelTreino");
  if(nivelAluno.isBlank())nivelAluno="Iniciante";
  if(!nivelValido(nivelAluno))throw new IllegalArgumentException("O nível de treino do aluno é inválido");
  int nivelMaximo=indiceNivel(nivelAluno);
  List<Long> ids=exercicioIds(campos);
  List<String> prescricao=new ArrayList<>();
  for(Long id:ids){
   Registro exercicio=obter(id,"exercicio");
   int nivelExercicio=indiceNivel(campo(exercicio.campos,"nivel"));
   if(nivelExercicio<0||nivelExercicio>nivelMaximo)throw new IllegalArgumentException("O nível do exercício "+exercicio.nome+" não é compatível com o aluno");
   String series=campo(campos,"series_"+id);
   String repeticoes=campo(campos,"repeticoes_"+id);
   String descanso=campo(campos,"descansoSegundos_"+id);
   prescricao.add(exercicio.nome+" — "+series+" séries × "+repeticoes+" repetições, "+descanso+" s de descanso");
  }
  Registro ficha=criar(t,n,v,ref,"PENDENTE",String.join("; ",prescricao));
  ficha.campos.put("exercicioIds",String.join(",",ids.stream().map(String::valueOf).toList()));
  return ficha;
 }
 case "aprovar": {Registro r=obter(ref,"ficha");if(!"PENDENTE".equals(r.estado))throw new IllegalArgumentException("Somente fichas pendentes podem ser aprovadas");r.estado="APROVADA";return repo.save(r);}
 case "execucao": {
  Registro ficha=obter(ref,"ficha");
  if(!"APROVADA".equals(ficha.estado))throw new IllegalArgumentException("A ficha precisa estar aprovada antes de registrar a execução");
  if(v<1||v!=Math.floor(v))throw new IllegalArgumentException("Informe uma quantidade inteira e positiva de séries");
  Long exercicioId;
  try{exercicioId=Long.valueOf(acao);}catch(NumberFormatException e){throw new IllegalArgumentException("Exercício inválido");}
  if(!Arrays.asList(ficha.campos.getOrDefault("exercicioIds","").split(",")).contains(exercicioId.toString()))throw new IllegalArgumentException("O exercício não pertence à ficha selecionada");
  Registro exercicio=obter(exercicioId,"exercicio");
  validarCarga(campo(campos,"carga"));
  String repeticoes=campo(campos,"repeticoes");
  String data=campo(campos,"data");
  Registro execucao=criar(t,exercicio.nome,v,ref,"REGISTRADO",data+" | "+v+" séries × "+repeticoes+" repetições");
  campos.put("exercicioId",exercicio.id.toString());
  campos.put("alunoId",ficha.referencia.toString());
  return execucao;
 }
 case "meta": {obter(ref,"aluno");if(v<=0)throw new IllegalArgumentException("Meta positiva");Registro base=obter(Long.valueOf(acao),"avaliacao");if(!Objects.equals(base.referencia,ref)||!base.nome.equalsIgnoreCase(n)||base.valor==v)throw new IllegalArgumentException("Avaliação inicial incompatível ou igual ao alvo");return criar(t,n,v,ref,"ATIVA",base.id+"|"+base.valor+"|0");}
 case "progresso": {Registro m=obter(ref,"meta");Registro a=obter(Long.valueOf(acao),"avaliacao");String[] partes=m.detalhe.split("\\|");if(partes.length!=3)throw new IllegalArgumentException("Meta antiga: crie uma nova com avaliação inicial");Registro base=obter(Long.valueOf(partes[0]),"avaliacao");if(!Objects.equals(a.referencia,m.referencia)||!a.nome.equalsIgnoreCase(m.nome)||a.id<=base.id)throw new IllegalArgumentException("Selecione avaliação posterior da mesma medida e aluno");double inicial=Double.parseDouble(partes[1]);double p=(a.valor-inicial)/(m.valor-inicial)*100;m.estado=p>=100?"ATINGIDA":"ATIVA";m.detalhe=partes[0]+"|"+inicial+"|"+Math.round(p);repo.save(m);return criar(t,m.nome,a.valor,m.id,"REGISTRADO","Avaliação "+a.id+" | "+Math.round(p)+"%");}
 case "ordem": {Registro d=obter(ref,"defeito");Registro e=obter(d.referencia,"equipamento");if(e.estado.equals("BLOQUEADO"))throw new IllegalArgumentException("Equipamento já bloqueado");e.estado="BLOQUEADO";repo.save(e);return criar(t,n,v,ref,"ABERTA",acao);}
 case "concluir": {Registro o=obter(ref,"ordem");Registro d=obter(o.referencia,"defeito");Registro e=obter(d.referencia,"equipamento");if(!o.estado.equals("ABERTA"))throw new IllegalArgumentException("Ordem já concluída");o.estado="CONCLUIDA";e.estado="DISPONIVEL";repo.save(e);return repo.save(o);}
 default: throw new IllegalArgumentException("Operação desconhecida"); }
 }
}
