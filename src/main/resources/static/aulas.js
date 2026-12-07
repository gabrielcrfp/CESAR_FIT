// Módulo Aulas coletivas. Carregado antes do script principal; usa os globais dele (data, editing, tipo,
// current, specs, extras, salvando, $, el, render, load...) apenas em tempo de execução.
// Os dados e as regras vêm dos casos de uso de Aulas (/api/aulas/...).

const RECURSOS_AULAS={modalidade:'modalidades',sala:'salas',aula:'aulas'};
const NOMES_TIPOS_AULAS={modalidade:'Modalidade',sala:'Sala',aula:'Aula',reserva:'Reserva'};
const SITUACOES_AULA={ABERTA:'Aberta',LOTADA:'Lotada',EM_ANDAMENTO:'Em andamento',ENCERRADA:'Chamada pendente',REALIZADA:'Realizada',CANCELADA:'Cancelada'};
const ESTADOS_RESERVA={CONFIRMADA:'Confirmada',FILA:'Fila de espera',PRESENTE:'Presente',FALTA:'Falta',CANCELADA:'Cancelada'};
const diaDaSemana=new Intl.DateTimeFormat('pt-BR',{weekday:'short'});
let aulaEscolhida='';
let tabelaAulasRecolhida=false;
let gradeAulasRecolhida=false;
let cartoesAulasRecolhidos=false;
let formularioAulasRecolhido=false;
let ultimoFormularioAulas='';
/** Cada operação mostra no histórico só os registros dela. */
const HISTORICO_POR_OPERACAO={
 reserva:['reserva','Histórico de reservas','Nenhuma reserva feita ainda.'],
 cancelar:['reserva','Histórico de reservas','Nenhuma reserva feita ainda.'],
 aula:['aula','Histórico de aulas','Nenhuma aula agendada ainda.'],
 modalidade:['modalidade','Histórico de modalidades','Nenhuma modalidade cadastrada ainda.'],
 sala:['sala','Histórico de salas','Nenhuma sala cadastrada ainda.']
};

/** Lista geral + listas do Treino (treino.js) + listas de Aulas. */
const carregarRegistrosSemAulas=carregarRegistros;
carregarRegistros=async function(){
 const caminhos=['modalidades','salas','aulas','reservas'].map(recurso=>'/api/aulas/'+recurso);
 const [base,...respostas]=await Promise.all([carregarRegistrosSemAulas(),...caminhos.map(caminho=>fetch(caminho))]);
 if(respostas.some(resposta=>!resposta.ok))throw Error('Falha ao carregar as aulas');
 return [...base,...(await Promise.all(respostas.map(resposta=>resposta.json()))).flat()];
};

function configurarAulas(){
 specs.aula=['Agendar aula',N('Nome da aula'),R('Modalidade','modalidade'),V('Vagas')];
 extras.aula=[['data','Data','date',true],['inicio','Início','time',true],['fim','Término','time',true],['salaId','Sala',[],true],['instrutorId','Instrutor',[],true]];
 specs.reserva=['Reservar vaga',R('Aula','aula'),A('Aluno','aluno')];
 specs.cancelar=['Cancelar reserva',R('Reserva','reserva')];
 const enviarBase=$('form').onsubmit;
 $('form').onsubmit=evento=>current==='Aulas'?enviarFormularioAulas(evento):enviarBase(evento);
 const atualizarBase=atualizarResultados;
 atualizarResultados=function(){
  atualizarBase();
  if(current==='Aulas'){
   $('indicadores').replaceChildren(...indicadoresAulas().map(([rotulo,valor])=>el('strong',rotulo+': '+valor)));
   renderizarTabelaAulas();
  }
  renderizarGradeAulas();
 };
 $('busca').oninput=()=>{if(current==='Aulas'&&$('busca').value.trim())cartoesAulasRecolhidos=false;atualizarResultados();};
 $('alternarTabela').onclick=()=>{tabelaAulasRecolhida=!tabelaAulasRecolhida;renderizarGradeAulas()};
}

// ---------- Leitura dos dados ----------

// Nome próprio: treino.js já define registroPorId(tipo,id), com os parâmetros na ordem inversa.
function registroDeAulasPorId(id,tipoRegistro){
 return data.find(x=>x.tipo===tipoRegistro&&String(x.id)===String(id));
}

function reservasDaAula(aula){
 const reservas=data.filter(x=>x.tipo==='reserva'&&String(x.referencia)===String(aula.id));
 return {
  confirmadas:reservas.filter(x=>['CONFIRMADA','PRESENTE','FALTA'].includes(x.estado)).sort((a,b)=>a.id-b.id),
  fila:reservas.filter(x=>x.estado==='FILA').sort((a,b)=>Number(a.campos?.posicaoFila||0)-Number(b.campos?.posicaoFila||0))
 };
}

function situacaoAula(aula){
 return aula.campos?.situacao||aula.estado;
}

function aceitaReservas(aula){
 return ['ABERTA','LOTADA'].includes(situacaoAula(aula))&&aula.campos?.instrutorInativo!=='true';
}

function vagasLivres(aula){
 return Number(aula.campos?.vagasLivres??0);
}

function dataCurta(texto){
 if(!texto)return '';
 const [ano,mes,dia]=texto.split('-');
 const semana=diaDaSemana.format(new Date(Number(ano),Number(mes)-1,Number(dia))).replace('.','');
 return semana.charAt(0).toUpperCase()+semana.slice(1)+', '+dia+'/'+mes;
}

function quandoAula(aula){
 const c=aula.campos||{};
 if(!c.data)return 'Sem data e horário definidos';
 return dataCurta(c.data)+' · '+c.inicio+'–'+c.fim+(c.sala?' — '+c.sala:'');
}

function ordemAula(aula){
 const c=aula.campos||{};
 const passada=['REALIZADA','CANCELADA'].includes(situacaoAula(aula))?1:0;
 return passada+' '+(c.data||'9999-99-99')+' '+(c.inicio||'99:99');
}

function alunoComMatriculaAtiva(aluno){
 return aluno.estado!=='INATIVO'&&data.some(x=>x.tipo==='matricula'&&x.referencia===aluno.id&&estadoExibido(x)==='ATIVA');
}

/** Mesma regra do back-end: uma das especialidades do instrutor tem o nome da modalidade (sem acentos/maiúsculas). */
function normalizarTexto(texto){
 return String(texto??'').normalize('NFD').replace(/\p{M}/gu,'').trim().replace(/\s+/g,' ').toLowerCase();
}

function instrutorAtende(instrutor,modalidade){
 const alvo=normalizarTexto(modalidade?.nome);
 if(!alvo)return true;
 return normalizarTexto(instrutor.campos?.especialidade).split(/\s*(?:,|;|\/|\||\se\s)\s*/).includes(alvo);
}

function indicadoresAulas(){
 const aulas=data.filter(x=>x.tipo==='aula');
 const proximas=aulas.filter(aceitaReservas);
 const reservas=data.filter(x=>x.tipo==='reserva');
 return [
  ['Próximas aulas',proximas.length],
  ['Reservas confirmadas',reservas.filter(x=>x.estado==='CONFIRMADA'&&proximas.some(a=>a.id===x.referencia)).length],
  ['Fila de espera',reservas.filter(x=>x.estado==='FILA').length],
  ['Vagas livres',proximas.reduce((total,aula)=>total+vagasLivres(aula),0)],
  ['Chamadas pendentes',aulas.filter(a=>a.campos?.podeFecharChamada==='true').length]
 ];
}

function valorExibido(x){
 if(x.tipo==='aula')return (x.campos?.confirmadas??0)+'/'+x.valor+' vagas';
 if(x.tipo==='sala')return x.campos?.capacidade?'Até '+x.campos.capacidade+' pessoas':'—';
 if(x.tipo==='modalidade')return x.campos?.duracao?x.campos.duracao+' min':'—';
 if(x.tipo==='reserva')return x.estado==='FILA'&&x.campos?.posicaoFila?x.campos.posicaoFila+'º na fila':'—';
 return x.valor;
}

function estadoAulasExibido(x){
 if(x.tipo==='aula')return SITUACOES_AULA[situacaoAula(x)]||x.estado;
 if(x.tipo==='reserva')return ESTADOS_RESERVA[x.estado]||x.estado;
 return 'Registrada';
}

function detalheAulasExibido(x){
 if(x.tipo==='reserva'){
  const aula=registroDeAulasPorId(x.referencia,'aula');
  const motivo=x.campos?.motivoCancelamento?' · '+x.campos.motivoCancelamento:'';
  return (aula?aula.nome+' ('+quandoAula(aula)+')':'Aula #'+x.referencia)+motivo;
 }
 if(x.tipo==='aula')return [x.campos?.modalidade,quandoAula(x),x.campos?.instrutor].filter(Boolean).join(' · ');
 if(x.tipo==='sala')return x.campos?.local||'';
 if(x.tipo==='modalidade')return x.campos?.descricao||'';
 return x.detalhe||'';
}

// ---------- Setinhas de recolher ----------

/** Transforma um título em botão com setinha de recolher/expandir. */
function tituloRecolhivel(titulo,texto,aberto,aoAlternar){
 const botao=el('button',texto);
 botao.type='button';
 botao.className='botao-recolher';
 botao.setAttribute('aria-expanded',String(aberto));
 botao.title=aberto?'Recolher':'Expandir';
 const seta=el('span','');
 seta.className='seta-recolher';
 seta.setAttribute('aria-hidden','true');
 botao.append(seta);
 botao.onclick=aoAlternar;
 titulo.replaceChildren(botao);
}

function aplicarRecolherFormularioAulas(){
 const ativo=current==='Aulas';
 $('painelPrincipal').classList.toggle('form-aula-recolhido',ativo&&formularioAulasRecolhido);
 if(!ativo)return;
 tituloRecolhivel($('operacao'),$('operacao').textContent,!formularioAulasRecolhido,()=>{
  formularioAulasRecolhido=!formularioAulasRecolhido;
  aplicarRecolherFormularioAulas();
 });
}

/** Setinha dentro do campo de pesquisa: recolhe só os cartões das aulas. */
function setaDaPesquisa(ativo){
 let seta=$('recolherCartoes');
 if(!seta){
  seta=el('button','');
  seta.type='button';
  seta.id='recolherCartoes';
  seta.className='botao-recolher';
  seta.setAttribute('aria-controls','gradeAulas');
  const icone=el('span','');
  icone.className='seta-recolher';
  icone.setAttribute('aria-hidden','true');
  seta.append(icone);
  seta.onclick=()=>{cartoesAulasRecolhidos=!cartoesAulasRecolhidos;renderizarGradeAulas()};
  $('busca').parentElement.append(seta);
 }
 seta.hidden=!ativo;
 seta.setAttribute('aria-expanded',String(!cartoesAulasRecolhidos));
 seta.title=seta.ariaLabel=cartoesAulasRecolhidos?'Mostrar aulas':'Recolher aulas';
}

// ---------- Mensagens de pesquisa ----------

function primeiroQueContem(tipoRegistro,consulta){
 return data.find(x=>x.tipo===tipoRegistro&&normalizarTexto(x.nome).includes(consulta));
}

/** Explica por que a pesquisa não achou aula, conforme o que foi digitado (sala, aluno, instrutor...). */
function mensagemGradeSemResultado(termo){
 const consulta=normalizarTexto(termo);
 const sala=primeiroQueContem('sala',consulta);
 if(sala)return 'A sala '+sala.nome+' não tem aulas agendadas.';
 const modalidade=primeiroQueContem('modalidade',consulta);
 if(modalidade)return 'Nenhuma aula de '+modalidade.nome+' agendada.';
 const instrutor=primeiroQueContem('instrutor',consulta);
 if(instrutor)return instrutor.nome+' não tem aulas agendadas.';
 const aluno=primeiroQueContem('aluno',consulta);
 if(aluno)return aluno.nome+' não tem reservas em nenhuma aula.';
 return 'Nada encontrado para “'+termo.trim()+'”. Pesquise pelo nome da aula, do aluno, do instrutor, da sala ou pelo dia (ex.: 12/11).';
}

const NOMES_HISTORICO={reserva:'reserva',aula:'aula',modalidade:'modalidade',sala:'sala'};

// ---------- Envio para a API ----------

async function chamarApiAulas(caminho,metodo='POST',corpo={}){
 const resposta=await fetch('/api/aulas/'+caminho,{method:metodo,headers:{'Content-Type':'application/json'},
  body:metodo==='DELETE'?undefined:JSON.stringify(corpo)});
 const resultado=metodo==='DELETE'&&resposta.ok?{}:await resposta.json().catch(()=>null);
 if(!resposta.ok||!resultado)throw Error(resultado?.erro||'Não foi possível concluir a operação.');
 return resultado;
}

async function executarAcaoAulas(acao,botao){
 if(salvando)return;
 salvando=true;
 if(botao)botao.disabled=true;
 try{
  const resultado=await acao();
  editing=null;
  await load();
  $('msg').textContent=resultado?.mensagem||'Operação concluída.';
 }catch(erro){
  $('msg').textContent=erro.message;
 }finally{
  salvando=false;
  if(botao)botao.disabled=false;
 }
}

function enviarFormularioAulas(evento){
 evento.preventDefault();
 const valores=Object.fromEntries(new FormData(evento.target));
 const campos=Object.fromEntries(Object.entries(valores).filter(([k])=>k.startsWith('extra_')).map(([k,v])=>[k.slice(6),v]));
 const referencia=valores.referencia?Number(valores.referencia):editing?.referencia??null;
 let caminho;
 let metodo='POST';
 let corpo={};
 if(tipo==='reserva'){
  caminho='reservas';
  corpo={referencia,campos:{alunoId:valores.acao||''}};
 }else if(tipo==='cancelar'){
  if(!valores.referencia){$('msg').textContent='Selecione a reserva.';return;}
  caminho='reservas/'+valores.referencia+'/cancelamento';
 }else{
  caminho=RECURSOS_AULAS[tipo]+(editing?'/'+editing.id:'');
  metodo=editing?'PUT':'POST';
  if(tipo==='aula')campos.capacidade=valores.valor??'';
  corpo={nome:valores.nome||'',valor:valores.valor??'',referencia,detalhes:'',campos};
 }
 executarAcaoAulas(()=>chamarApiAulas(caminho,metodo,corpo),evento.submitter);
}

function editarRegistroAulas(registro){
 if(salvando)return;
 tipo=registro.tipo;
 editing=registro;
 $('msg').textContent='';
 render();
 window.scrollTo(0,0);
}

function excluirRegistroAulas(registro,botao){
 if(!confirm('Excluir '+registro.nome+'?'))return;
 executarAcaoAulas(async()=>{
  await chamarApiAulas(RECURSOS_AULAS[registro.tipo]+'/'+registro.id,'DELETE');
  return {mensagem:NOMES_TIPOS_AULAS[registro.tipo]+' '+registro.nome+' excluída.'};
 },botao);
}

function cancelarAulaDaGrade(aula,botao){
 const {confirmadas,fila}=reservasDaAula(aula);
 const afetados=confirmadas.length+fila.length;
 if(!confirm('Cancelar a aula '+aula.nome+'?'+(afetados?' As '+afetados+' reservas também serão canceladas.':'')))return;
 executarAcaoAulas(()=>chamarApiAulas('aulas/'+aula.id+'/cancelamento'),botao);
}

function registrarPresencaDaReserva(reserva,botao){
 executarAcaoAulas(()=>chamarApiAulas('reservas/'+reserva.id+'/presenca'),botao);
}

function fecharChamadaDaAula(aula,botao){
 const pendentes=reservasDaAula(aula).confirmadas.filter(r=>r.estado==='CONFIRMADA').length;
 if(!confirm('Fechar a chamada de '+aula.nome+'?'+(pendentes?' '+pendentes+(pendentes===1?' aluno sem check-in vai ficar':' alunos sem check-in vão ficar')+' com falta.':'')))return;
 executarAcaoAulas(()=>chamarApiAulas('aulas/'+aula.id+'/chamada'),botao);
}

function cancelarReservaDaAula(reserva,botao){
 if(!confirm('Cancelar a reserva de '+reserva.nome+'?'))return;
 executarAcaoAulas(()=>chamarApiAulas('reservas/'+reserva.id+'/cancelamento'),botao);
}

function abrirReserva(aula){
 if(salvando)return;
 editing=null;
 tipo='reserva';
 aulaEscolhida=String(aula.id);
 formularioAulasRecolhido=false;
 $('msg').textContent='';
 render();
 $('painelPrincipal').scrollIntoView({behavior:'smooth'});
 $('form').elements.acao?.focus({preventScroll:true});
}

// ---------- Formulários ----------

function ajudaFormulario(texto){
 const ajuda=el('p',texto);
 ajuda.id='ajuda';
 $('form').insertBefore(ajuda,$('salvarFormulario'));
}

function preencherSelect(select,vazio,opcoes,valor){
 select.replaceChildren(new Option(vazio,''),...opcoes.map(([rotulo,id])=>new Option(rotulo,id)));
 select.value=valor??'';
}

function ajustarFormularioAulas(){
 const form=$('form');
 if(tipo!==ultimoFormularioAulas){formularioAulasRecolhido=false;ultimoFormularioAulas=tipo;}
 if(editing&&NOMES_TIPOS_AULAS[tipo])$('operacao').textContent='Editar '+NOMES_TIPOS_AULAS[tipo].toLowerCase();
 if(tipo==='aula')ajustarFormularioAula(form);
 if(tipo==='reserva'){
  const aulas=data.filter(x=>x.tipo==='aula'&&aceitaReservas(x)).sort((a,b)=>ordemAula(a).localeCompare(ordemAula(b)));
  preencherSelect(form.elements.referencia,aulas.length?'Selecione…':'Nenhuma aula aberta para reservas',aulas.map(aula=>{
   const livres=vagasLivres(aula);
   const fila=reservasDaAula(aula).fila.length;
   return [aula.nome+' · '+quandoAula(aula)+' · '+(livres?livres+(livres===1?' vaga livre':' vagas livres'):'lotada, fila: '+fila),aula.id];
  }),aulaEscolhida);
  aulaEscolhida='';
  const alunos=data.filter(x=>x.tipo==='aluno').sort((a,b)=>a.nome.localeCompare(b.nome));
  preencherSelect(form.elements.acao,'Selecione…',alunos.map(aluno=>[aluno.nome+(aluno.campos?.cpf?' · '+aluno.campos.cpf:'')
   +(alunoComMatriculaAtiva(aluno)?'':' · sem matrícula ativa'),aluno.id]));
  ajudaFormulario('Reservam alunos com matrícula vigente em um plano com aulas coletivas (Completo ou Premium). '
   +'Com a aula lotada, o aluno entra na fila e assume a vaga quando alguém cancelar. 3 faltas em 30 dias bloqueiam novas reservas por 7 dias.');
 }
 if(tipo==='cancelar'){
  const reservas=data.filter(x=>x.tipo==='reserva'&&x.campos?.podeCancelar==='true').sort((a,b)=>a.nome.localeCompare(b.nome));
  preencherSelect(form.elements.referencia,reservas.length?'Selecione…':'Nenhuma reserva que ainda possa ser cancelada',reservas.map(r=>{
   const aula=registroDeAulasPorId(r.referencia,'aula');
   return [r.nome+' — '+(aula?aula.nome+' ('+quandoAula(aula)+')':'Aula #'+r.referencia)+' · '+(r.estado==='FILA'?'fila de espera':'confirmada'),r.id];
  }));
  ajudaFormulario('Vagas confirmadas podem ser canceladas até 30 minutos antes do início; quem está na fila pode sair '
   +'até a aula começar. A vaga liberada vai para o primeiro da fila. O check-in abre 15 minutos antes, e quem tinha vaga e não fez check-in leva falta ao fechar a chamada.');
 }
 if(tipo==='modalidade'){
  const duracao=form.elements.extra_duracao;
  duracao.required=false;
  duracao.min=15;
  duracao.max=240;
  duracao.step=1;
  ajudaFormulario('O nome não pode se repetir. A duração (opcional) preenche o término ao agendar uma aula.');
 }
 if(tipo==='sala'){
  const capacidade=form.elements.extra_capacidade;
  capacidade.min=1;
  capacidade.max=200;
  capacidade.step=1;
  ajudaFormulario('A capacidade da sala limita as vagas das aulas agendadas nela.');
 }
 alinharCamposAulas();
 aplicarRecolherFormularioAulas();
}

function ajustarFormularioAula(form){
 const modalidade=form.elements.referencia;
 modalidade.disabled=false;
 const modalidades=data.filter(x=>x.tipo==='modalidade');
 preencherSelect(modalidade,modalidades.length?'Selecione…':'Cadastre uma modalidade primeiro',
  modalidades.map(m=>[m.nome+(m.campos?.duracao?' · '+m.campos.duracao+' min':''),m.id]),editing?.referencia);
 const vagas=form.elements.valor;
 vagas.min=1;
 vagas.step=1;
 const dataAula=form.elements.extra_data;
 dataAula.min=new Date().toLocaleDateString('sv-SE');
 const inicio=form.elements.extra_inicio;
 const fim=form.elements.extra_fim;
 const sala=form.elements.extra_salaId;
 const salas=data.filter(x=>x.tipo==='sala');
 preencherSelect(sala,salas.length?'Selecione…':'Cadastre uma sala primeiro',
  salas.map(s=>[s.nome+(s.campos?.capacidade?' · até '+s.campos.capacidade+' pessoas':''),s.id]),editing?.campos?.salaId);
 const instrutor=form.elements.extra_instrutorId;
 const atualizarInstrutores=()=>{
  const escolhida=registroDeAulasPorId(modalidade.value,'modalidade');
  const anterior=instrutor.value||editing?.campos?.instrutorId;
  const aptos=data.filter(x=>x.tipo==='instrutor'&&x.estado!=='INATIVO'&&instrutorAtende(x,escolhida));
  preencherSelect(instrutor,aptos.length?'Selecione…':escolhida?'Nenhum instrutor ativo atende '+escolhida.nome:'Cadastre um instrutor em Treinos',
   aptos.map(i=>[i.nome+(i.campos?.especialidade?' · '+i.campos.especialidade:''),i.id]),aptos.some(i=>String(i.id)===String(anterior))?anterior:'');
 };
 const atualizarLimite=()=>{
  const limite=Number(registroDeAulasPorId(sala.value,'sala')?.campos?.capacidade||0);
  if(limite>0){vagas.max=limite;vagas.title='Máximo de '+limite+' vagas nesta sala';}
  else{vagas.removeAttribute('max');vagas.title='';}
 };
 const sugerirTermino=()=>{
  const duracao=Number(registroDeAulasPorId(modalidade.value,'modalidade')?.campos?.duracao||0);
  if(!duracao||!inicio.value||fim.value)return;
  const [h,m]=inicio.value.split(':').map(Number);
  const total=h*60+m+duracao;
  if(total<24*60)fim.value=String(Math.floor(total/60)).padStart(2,'0')+':'+String(total%60).padStart(2,'0');
 };
 modalidade.addEventListener('change',()=>{atualizarInstrutores();sugerirTermino();});
 sala.addEventListener('change',atualizarLimite);
 inicio.addEventListener('change',sugerirTermino);
 atualizarInstrutores();
 atualizarLimite();
 ajudaFormulario(modalidades.length&&salas.length
  ?'O instrutor precisa atender a modalidade e não pode ter outra aula no mesmo horário; a sala também não. As vagas não passam da capacidade da sala.'
  :'Antes de agendar, cadastre pelo menos uma modalidade e uma sala (e um instrutor em Treinos).');
}

/** Nenhum campo fica sozinho pela metade da linha nos formulários de Aulas. */
function alinharCamposAulas(){
 const campos=[...$('form').children].filter(x=>x.tagName==='LABEL');
 for(const campo of campos)campo.style.gridColumn='';
 if(campos.length>1&&(campos.length-1)%2===1)campos[campos.length-1].style.gridColumn='1/-1';
}

// ---------- Tabela (histórico de registros) ----------

function botaoAulas(rotulo,acao,classe){
 const botao=el('button',rotulo);
 botao.type='button';
 if(classe)botao.className=classe;
 botao.onclick=()=>acao(botao);
 return botao;
}

function renderizarTabelaAulas(){
 const [tipoDoHistorico,titulo,vazio]=HISTORICO_POR_OPERACAO[tipo]||HISTORICO_POR_OPERACAO.reserva;
 $('alternarTabela').firstChild.textContent=titulo;
 const registros=registrosDaPagina().filter(x=>x.tipo===tipoDoHistorico);
 if(!registros.length){
  const linha=document.createElement('tr');
  const termo=$('busca').value.trim();
  const celula=el('td',termo?'Nenhuma '+NOMES_HISTORICO[tipoDoHistorico]+' encontrada para “'+termo+'”.':vazio);
  celula.colSpan=6;
  celula.style.color='var(--muted)';
  linha.append(celula);
  $('rows').replaceChildren(linha);
  return;
 }
 $('rows').replaceChildren(...registros.map(x=>{
  const linha=document.createElement('tr');
  for(const valor of [x.nome,NOMES_TIPOS_AULAS[x.tipo]||x.tipo,valorExibido(x),estadoAulasExibido(x),detalheAulasExibido(x)])linha.append(el('td',String(valor??'')));
  const acoes=el('td','');
  acoes.append(botaoAulas('Ver',()=>alert([x.nome,NOMES_TIPOS_AULAS[x.tipo]+' · '+estadoAulasExibido(x),detalheAulasExibido(x)].filter(Boolean).join('\n'))));
  if(['modalidade','sala'].includes(x.tipo)){
   acoes.append(botaoAulas('Editar',()=>editarRegistroAulas(x)),botaoAulas('Excluir',botao=>excluirRegistroAulas(x,botao),'botao-perigo-aula'));
  }
  if(x.tipo==='aula'&&['ABERTA','LOTADA'].includes(situacaoAula(x))){
   acoes.append(botaoAulas('Editar',()=>editarRegistroAulas(x)),botaoAulas('Cancelar aula',botao=>cancelarAulaDaGrade(x,botao),'botao-perigo-aula'));
  }
  if(x.tipo==='aula'&&x.campos?.podeFecharChamada==='true'){
   acoes.append(botaoAulas('Fechar chamada',botao=>fecharChamadaDaAula(x,botao)));
  }
  if(x.tipo==='reserva'&&x.campos?.podeRegistrarPresenca==='true'){
   acoes.append(botaoAulas('Check-in',botao=>registrarPresencaDaReserva(x,botao)));
  }
  if(x.tipo==='reserva'&&x.campos?.podeCancelar==='true'){
   acoes.append(botaoAulas('Cancelar',botao=>cancelarReservaDaAula(x,botao),'botao-perigo-aula'));
  }
  linha.append(acoes);
  return linha;
 }));
}

// ---------- Grade de aulas (cartões) ----------

function listaReservas(titulo,reservas,vazio,comPosicao){
 const bloco=el('div','');
 bloco.className='reservas-aula';
 bloco.append(el('h4',titulo+' ('+reservas.length+')'));
 if(!reservas.length){bloco.append(el('p',vazio));return bloco;}
 const lista=el('ul','');
 reservas.forEach((reserva,indice)=>{
  const item=el('li','');
  const nome=el('span',(comPosicao?(indice+1)+'º · ':'')+reserva.nome);
  if(['PRESENTE','FALTA'].includes(reserva.estado)){
   const marca=el('b',reserva.estado==='PRESENTE'?' · presente':' · falta');
   marca.className=reserva.estado==='PRESENTE'?'marca-presente':'marca-falta';
   nome.append(marca);
  }
  item.append(nome);
  if(reserva.campos?.podeRegistrarPresenca==='true'){
   const checkin=botaoAulas('Check-in',botao=>registrarPresencaDaReserva(reserva,botao),'botao-checkin');
   checkin.setAttribute('aria-label','Registrar presença de '+reserva.nome);
   item.append(checkin);
  }
  if(reserva.campos?.podeCancelar==='true'){
   const cancelar=botaoAulas('Cancelar',botao=>cancelarReservaDaAula(reserva,botao));
   cancelar.setAttribute('aria-label','Cancelar reserva de '+reserva.nome);
   item.append(cancelar);
  }
  lista.append(item);
 });
 bloco.append(lista);
 return bloco;
}

function seloAula(aula){
 const situacao=situacaoAula(aula);
 if(aula.campos?.instrutorInativo==='true'&&['ABERTA','LOTADA'].includes(situacao))return 'Instrutor inativo';
 if(situacao==='ABERTA'){const livres=vagasLivres(aula);return livres===1?'1 vaga livre':livres+' vagas livres';}
 return SITUACOES_AULA[situacao]||situacao;
}

function renderizarGradeAulas(){
 const grade=$('gradeAulas');
 const ativo=current==='Aulas';
 grade.hidden=!ativo;
 grade.replaceChildren();
 $('tituloTabela').hidden=!ativo||$('tabelaRegistros').hidden;
 $('caixaTabela').hidden=ativo&&tabelaAulasRecolhida;
 $('estadoBusca').hidden=ativo;
 $('alternarTabela').setAttribute('aria-expanded',String(!tabelaAulasRecolhida));
 $('alternarTabela').title=tabelaAulasRecolhida?'Mostrar registros':'Recolher registros';
 $('lista').classList.toggle('aulas',ativo);
 $('lista').classList.toggle('grade-recolhida',ativo&&gradeAulasRecolhida);
 $('lista').classList.toggle('cartoes-recolhidos',ativo&&cartoesAulasRecolhidos);
 setaDaPesquisa(ativo);
 if(!ativo){$('painelPrincipal').classList.remove('form-aula-recolhido');return;}
 tituloRecolhivel($('tituloLista'),'Grade de aulas',!gradeAulasRecolhida,()=>{gradeAulasRecolhida=!gradeAulasRecolhida;renderizarGradeAulas()});
 $('rotuloBusca').textContent='Pesquisar aulas, alunos ou salas';
 $('busca').placeholder='Nome da aula, aluno, instrutor, dia ou sala';

 const consulta=normalizarTexto($('busca').value);
 const todas=data.filter(x=>x.tipo==='aula').sort((a,b)=>ordemAula(a).localeCompare(ordemAula(b)));
 const proximas=todas.filter(aula=>['ABERTA','LOTADA','EM_ANDAMENTO','ENCERRADA'].includes(situacaoAula(aula)));
 const aulas=(consulta?todas:proximas).filter(aula=>{
  if(!consulta)return true;
  const {confirmadas,fila}=reservasDaAula(aula);
  return [aula.nome,detalheAulasExibido(aula),...confirmadas.map(r=>r.nome),...fila.map(r=>r.nome)].some(t=>normalizarTexto(t).includes(consulta));
 });
 if(!aulas.length){
  const aviso=el('p',consulta?mensagemGradeSemResultado($('busca').value)
   :todas.length?'Nenhuma aula próxima. As realizadas e canceladas continuam no histórico abaixo.'
   :'Nenhuma aula agendada ainda. Cadastre modalidade e sala e depois use “Agendar aula”.');
  aviso.className='aviso-aulas';
  grade.append(aviso);
  return;
 }
 for(const aula of aulas)grade.append(cartaoAula(aula));
 const ocultas=todas.length-proximas.length;
 if(!consulta&&ocultas>0){
  const aviso=el('p',ocultas+(ocultas===1?' aula realizada ou cancelada está':' aulas realizadas ou canceladas estão')+' no histórico abaixo.');
  aviso.className='aviso-aulas';
  grade.append(aviso);
 }
}

function cartaoAula(aula){
 const {confirmadas,fila}=reservasDaAula(aula);
 const situacao=situacaoAula(aula);
 const cartao=el('article','');
 cartao.className='cartao-aula'+(situacao==='LOTADA'?' lotada':'')+(situacao==='REALIZADA'?' encerrada':'')
  +(situacao==='CANCELADA'?' encerrada cancelada':'');

 const topo=el('div','');
 topo.className='cartao-aula-topo';
 const linha=el('div','');
 const etiqueta=el('span',aula.campos?.modalidade||'Aula');
 etiqueta.className='etiqueta-aula';
 const selo=el('span',seloAula(aula));
 selo.className='selo-aula';
 linha.append(etiqueta,selo);
 const quando=el('p',[quandoAula(aula),aula.campos?.instrutor?'com '+aula.campos.instrutor:''].filter(Boolean).join(' · '));
 quando.className='cartao-aula-quando';
 topo.append(linha,el('h3',aula.nome),quando);

 const corpo=el('div','');
 corpo.className='cartao-aula-corpo';
 const ocupacao=el('div','');
 const numeros=el('div','');
 numeros.className='ocupacao-aula';
 numeros.append(el('span','Ocupação'),el('span',confirmadas.length+' de '+aula.valor));
 const barra=el('div','');
 barra.className='barra-aula';
 barra.setAttribute('role','progressbar');
 barra.setAttribute('aria-label','Ocupação de '+aula.nome);
 barra.setAttribute('aria-valuemin','0');
 barra.setAttribute('aria-valuemax',String(aula.valor));
 barra.setAttribute('aria-valuenow',String(confirmadas.length));
 const preenchido=el('span','');
 preenchido.style.width=Math.min(100,aula.valor?confirmadas.length/aula.valor*100:0)+'%';
 barra.append(preenchido);
 ocupacao.append(numeros,barra);
 corpo.append(ocupacao,listaReservas('Confirmados',confirmadas,'Nenhuma reserva ainda.',false));
 if(fila.length)corpo.append(listaReservas('Fila de espera',fila,'',true));

 const presentes=Number(aula.campos?.presentes||0);
 if(presentes||aula.campos?.podeFecharChamada==='true'){
  const chamada=el('p','Check-in: '+presentes+' de '+confirmadas.length);
  chamada.className='resumo-chamada';
  corpo.append(chamada);
 }
 if(aula.campos?.podeFecharChamada==='true'){
  const acoes=el('div','');
  acoes.className='acoes-cartao-aula';
  acoes.append(botaoAulas('Fechar chamada',botao=>fecharChamadaDaAula(aula,botao)));
  corpo.append(acoes);
 }else if(aceitaReservas(aula)){
  const acoes=el('div','');
  acoes.className='acoes-cartao-aula';
  acoes.append(botaoAulas(vagasLivres(aula)?'Reservar vaga':'Entrar na fila de espera',()=>abrirReserva(aula)),
   botaoAulas('Cancelar aula',botao=>cancelarAulaDaGrade(aula,botao),'botao-secundario-aula'));
  corpo.append(acoes);
 }
 cartao.append(topo,corpo);
 return cartao;
}
