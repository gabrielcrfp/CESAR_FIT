// Módulo Treinos. Carregado antes do script principal; usa os globais dele (data, editing, tipo,
// current, specs, extras, $, el, render, load...) apenas em tempo de execução.

const TREINO={
 grupos:['Peitoral','Costas','Ombros','Bíceps','Tríceps','Antebraço','Abdômen','Quadríceps','Posteriores de coxa','Glúteos','Panturrilha','Corpo inteiro','Cardio'],
 objetivos:['Hipertrofia','Emagrecimento','Condicionamento','Força','Resistência muscular','Saúde e mobilidade'],
 divisoes:['A','B','C','D','E'],
 maximoPorDivisao:10,
 semanasPadrao:8,
 duracoes:[['4','4 semanas'],['6','6 semanas'],['8','8 semanas'],['12','12 semanas'],['PERSONALIZADA','Outra data'],['INDETERMINADA','Sem prazo']],
 maximoDias:180
};

// Preparação de uma ficha nova vinda de outro ponto (botão "Ficha" do aluno ou "Renovar").
let fichaPreparada=null;
let cabecalhoOriginalTabela=null;
// Nas abas de Treinos a lista vem primeiro; o formulário de criação só abre sob demanda.
let formularioTreinoAberto=false;
let ultimaAbaTreino=null;
// Paginação de Exercícios e Fichas: 10 por página; volta à primeira ao trocar de aba ou de busca.
const POR_PAGINA_TREINO=10;
let paginaTreino=0;
let chavePaginaTreino='';
// Filtros escolhidos em cada aba (ao lado da busca); ficam guardados ao trocar de aba.
const filtrosTreino={exercicio:{},instrutor:{},ficha:{},meusAlunos:{},solicitacao:{}};

function configurarTreino() {
 specs.exercicio=['Exercícios',N('Exercício'),A('Detalhes')];
 extras.exercicio=[['musculo','Grupo muscular',TREINO.grupos,true]];
 specs.instrutor=['Instrutores',N('Nome completo')];
 extras.instrutor=[['cref','CREF','text',true],['especialidade','Especialidade'],['telefone','Telefone','tel'],['situacao','Situação',['ATIVO','INATIVO'],true]];
 specs.ficha=['Fichas',R('Aluno','aluno'),N('Título da ficha')];
 // Aba só do professor: as fichas que ele prescreveu (não grava nada; o formulário fica na aba Fichas).
 specs.meusAlunos=['Meus alunos'];
 // Pedidos de treino montados pelos alunos: o professor aprova (vira ficha) ou recusa.
 specs.solicitacao=['Pedidos dos alunos'];
 extras.ficha=[];
 const atualizarBase=atualizarResultados;
 atualizarResultados=function(){
  restaurarCabecalhoAoSairDoTreino();
  atualizarBase();
  renderizarTabelaTreino();
 };
 $('busca').oninput=atualizarResultados;
 // As abas de Treinos usam os endpoints próprios do módulo (/api/treino/...).
 const enviarBase=$('form').onsubmit;
 $('form').onsubmit=evento=>current==='Treinos'&&RECURSOS_TREINO[tipo]?enviarFormularioTreino(evento):enviarBase(evento);
 // Após salvar ou excluir, o formulário de criação volta a ficar fechado.
 const carregarBase=load;
 load=function(opcoes){
  if(!opcoes?.preservarFormulario)formularioTreinoAberto=false;
  return carregarBase(opcoes);
 };
}

const RECURSOS_TREINO={exercicio:'exercicios',instrutor:'instrutores',ficha:'fichas'};
const MENSAGENS_SALVO={exercicio:'Exercício salvo.',instrutor:'Instrutor salvo.',ficha:'Ficha salva e vigente.'};

/** Lista geral (/api) + listas do Treino, que vêm dos casos de uso de consulta (/api/treino/...). */
async function carregarRegistros() {
 const caminhos=['/api',...Object.values(RECURSOS_TREINO).map(recurso=>'/api/treino/'+recurso),'/api/treino/solicitacoes'];
 const respostas=await Promise.all(caminhos.map(caminho=>fetch(caminho)));
 if(respostas.some(resposta=>!resposta.ok))throw Error('Falha ao carregar registros');
 return (await Promise.all(respostas.map(resposta=>resposta.json()))).flat();
}

async function enviarFormularioTreino(evento) {
 evento.preventDefault();
 if(salvando)return;
 const valores=Object.fromEntries(new FormData(evento.target));
 const botaoEnviar=evento.submitter;
 salvando=true;
 if(botaoEnviar)botaoEnviar.disabled=true;
 try{
  const campos=Object.fromEntries(Object.entries(valores).filter(([k])=>k.startsWith('extra_')).map(([k,v])=>[k.slice(6),v]));
  const caminho='/api/treino/'+RECURSOS_TREINO[tipo]+(editing?'/'+editing.id:'');
  const resposta=await fetch(caminho,{method:editing?'PUT':'POST',headers:{'Content-Type':'application/json'},
   body:JSON.stringify({nome:valores.nome||'',referencia:editing?editing.referencia:valores.referencia?Number(valores.referencia):null,detalhes:valores.acao||'',campos})});
  const corpo=await resposta.json().catch(()=>null);
  if(!resposta.ok||!corpo)throw Error(corpo?.erro||'Não foi possível salvar. Confira os dados e tente novamente.');
  const eraEdicao=Boolean(editing);
  const alunoSalvo=valores.referencia||editing?.referencia;
  const tipoSalvo=tipo;
  $('msg').textContent=MENSAGENS_SALVO[tipo];
  editing=null;
  await load();
  if(tipoSalvo==='ficha'){
   const aluno=registroPorId('aluno',alunoSalvo)?.nome;
   const titulo=valores.nome||'Ficha';
   if(campos.solicitacaoId)mostrarConfirmacaoTreino('Pedido aprovado!','A ficha "'+titulo+'"'+(aluno?' de '+aluno:'')+' foi criada e já está vigente. O aluno vê o aviso na Minha área.');
   else mostrarConfirmacaoTreino(eraEdicao?'Ficha atualizada':'Ficha criada','"'+titulo+'"'+(aluno?' de '+aluno:'')+(eraEdicao?' foi salva.':' já está vigente.'));
  }
 }catch(erro){
  $('msg').textContent=erro.message;
 }finally{
  salvando=false;
  if(botaoEnviar)botaoEnviar.disabled=false;
 }
}

/* ---------- utilitários ---------- */

function hojeISO(){return new Date().toLocaleDateString('sv-SE')}
function somarDias(iso,dias){const d=new Date(iso+'T12:00:00');d.setDate(d.getDate()+dias);return d.toLocaleDateString('sv-SE')}
function diasEntre(inicio,fim){return Math.round((new Date(fim+'T12:00:00')-new Date(inicio+'T12:00:00'))/86400000)}
function dataBR(iso){if(!iso)return '—';const [a,m,d]=iso.split('-');return d+'/'+m+'/'+a}
function registroPorId(tipoRegistro,id){return data.find(x=>x.tipo===tipoRegistro&&String(x.id)===String(id))}
function selo(texto,classe){const s=el('span',texto);s.className='selo selo-'+classe;return s}
function botao(texto,acao,classe=''){
 const b=el('button',texto);
 b.type='button';
 b.className=('botao-pequeno '+classe).trim();
 b.onclick=acao;
 return b;
}
function rotulado(texto,campo,classe=''){
 const l=el('label',texto);
 if(classe)l.className=classe;
 l.append(campo);
 return l;
}
function criarSelect(nome,opcoes,valor='',vazio='Selecione…'){
 const s=document.createElement('select');
 if(nome)s.name=nome;
 if(vazio!==null)s.append(new Option(vazio,''));
 for(const opcao of opcoes){
  const [v,t]=Array.isArray(opcao)?opcao:[opcao,opcao];
  s.append(new Option(t,v));
 }
 s.value=valor??'';
 return s;
}
function criarInput(nome,tipoInput,valor='',atributos={}){
 const i=document.createElement('input');
 if(nome)i.name=nome;
 i.type=tipoInput;
 i.value=valor??'';
 for(const [k,v] of Object.entries(atributos))i.setAttribute(k,v);
 return i;
}

/* ---------- estado e leitura da ficha ---------- */

// VIGENTE, VENCIDA ou SUBSTITUIDA: calculado pelo backend (domínio).
function estadoFicha(ficha){return ficha.estado==='SUBSTITUIDA'?'SUBSTITUÍDA':ficha.estado}
function seloFicha(ficha){
 const estado=estadoFicha(ficha);
 return selo(estado,{VIGENTE:'vigente',VENCIDA:'vencida','SUBSTITUÍDA':'substituida'}[estado]||'substituida');
}
function exerciciosDaFicha(ficha){
 const c=ficha.campos||{};
 return String(c.exercicioIds||'').split(',').filter(Boolean).map(id=>({
  id,
  exercicio:registroPorId('exercicio',id),
  divisao:c['divisao_'+id]||'A',
  series:c['series_'+id]||'',
  repeticoes:c['repeticoes_'+id]||'',
  descanso:c['descansoSegundos_'+id]||'',
  carga:c['carga_'+id]||'',
  duracao:c['duracaoMinutos_'+id]||'',
  obs:c['obs_'+id]||''
 }));
}
// Cardio é prescrito por tempo (minutos), sem séries, repetições nem carga.
/** Miniatura da animação do exercício (ou a inicial do nome, se não houver). */
function miniaturaExercicio(exercicio,classe='miniatura-exercicio'){
 if(CesarExecucao.tem(exercicio)){
  const imagem=document.createElement('img');
  imagem.src=exercicio.campos.demonstracao;
  imagem.alt='';
  imagem.loading='lazy';
  imagem.className=classe;
  return imagem;
 }
 const vazio=el('span',(exercicio?.nome||'?').charAt(0).toUpperCase());
 vazio.className=classe+' sem-animacao';
 return vazio;
}
function ehCardio(exercicio){return exercicio?.campos?.musculo==='Cardio'}
function duracaoDaFicha(ficha){
 const c=ficha?.campos||{};
 if(TREINO.duracoes.some(([valor])=>valor===c.duracao))return c.duracao;
 if(!c.inicio)return String(TREINO.semanasPadrao);
 if(!c.validade)return 'INDETERMINADA';
 const dias=diasEntre(c.inicio,c.validade);
 return dias%7===0&&TREINO.duracoes.some(([valor])=>valor===String(dias/7))?String(dias/7):'PERSONALIZADA';
}
function textoVigencia(ficha){
 const c=ficha.campos||{};
 if(!c.inicio)return 'Não informada';
 if(!c.validade)return 'Desde '+dataBR(c.inicio)+' · indeterminada';
 return dataBR(c.inicio)+' a '+dataBR(c.validade);
}
/** Dias até a ficha vigente vencer, quando faltam 7 ou menos (0 = vence hoje); senão null. */
function diasParaVencer(ficha){
 const validade=ficha.campos?.validade;
 if(ficha.estado!=='VIGENTE'||!validade)return null;
 const dias=diasEntre(hojeISO(),validade);
 return dias>=0&&dias<=7?dias:null;
}
function seloVencendo(ficha){
 const dias=diasParaVencer(ficha);
 return dias==null?null:selo(dias===0?'Vence hoje':dias===1?'Vence amanhã':'Vence em '+dias+' dias','vencendo');
}
// Texto da vigência com o selo de "vence em N dias" quando está perto.
function vigenciaComAviso(ficha,texto=textoVigencia(ficha)){
 const aviso=seloVencendo(ficha);
 if(!aviso)return texto;
 const s=el('span',texto+' ');
 s.append(aviso);
 return s;
}
function divisoesDaFicha(ficha){return [...new Set(exerciciosDaFicha(ficha).map(x=>x.divisao))].sort()}
// Informado pelo backend (consulta ao contexto de Manutenção).
function equipamentoEmManutencao(exercicio){
 if(exercicio?.campos?.emManutencao!=='true')return null;
 return registroPorId('equipamento',exercicio.campos.equipamentoId)||{nome:'Equipamento'};
}
// O aluno pode ter várias fichas vigentes ao mesmo tempo, desde que cada treino (A, B, C…) esteja em uma só.
function fichasVigentesDoAluno(alunoId){
 return data.filter(x=>x.tipo==='ficha'&&String(x.referencia)===String(alunoId)&&x.estado!=='SUBSTITUIDA')
  .sort((a,b)=>b.id-a.id);
}

/* ---------- formulários ---------- */

const TEXTOS_TREINO={
 exercicio:{titulo:'Exercícios cadastrados',busca:'Pesquisar exercícios',dica:'Nome do exercício',vazio:'Nenhum exercício cadastrado ainda.',semResultado:'Nenhum exercício encontrado.',salvar:'Salvar exercício',novo:'Novo exercício',editar:'Editar exercício'},
 instrutor:{titulo:'Instrutores cadastrados',busca:'Pesquisar instrutores',dica:'Nome ou CREF',vazio:'Nenhum instrutor cadastrado ainda.',semResultado:'Nenhum instrutor encontrado.',salvar:'Salvar instrutor',novo:'Novo instrutor',editar:'Editar instrutor'},
 solicitacao:{titulo:'Pedidos de treino dos alunos',busca:'Pesquisar pedidos',dica:'Nome do aluno',vazio:'Nenhum pedido de treino recebido.',semResultado:'Nenhum pedido encontrado.'},
 meusAlunos:{titulo:'Meus alunos',busca:'Pesquisar meus alunos',dica:'Nome do aluno ou da ficha',vazio:'Você ainda não prescreveu fichas.',semResultado:'Nenhum aluno encontrado.',novo:'Nova ficha de treino'},
 ficha:{titulo:'Fichas de treino',busca:'Pesquisar fichas',dica:'Aluno ou título da ficha',vazio:'Nenhuma ficha criada ainda.',semResultado:'Nenhuma ficha encontrada.',salvar:'Salvar ficha',novo:'Nova ficha de treino',editar:'Editar ficha'}
};

// Pedidos dos alunos ficam dentro de Fichas, numa subdivisão; o contador aparece na aba Fichas e na subdivisão.
function pedidosPendentes(){
 const sessao=CesarSessao.atual();
 return data.filter(x=>x.tipo==='solicitacao'&&x.estado==='PENDENTE'
  &&(sessao?.perfil!=='PROFESSOR'||x.campos?.instrutorId===String(sessao.id))).length;
}
function contadorDePedidos(quantidade){
 const contador=el('span',String(quantidade));
 contador.className='contador-aba';
 contador.title=quantidade+(quantidade===1?' pedido aguardando':' pedidos aguardando');
 return contador;
}
function marcarPedidosPendentes(){
 $('subabasFichas')?.remove();
 if(current!=='Treinos')return;
 const pendentes=pedidosPendentes();
 const abaFichas=[...$('acoes').children].find(b=>b.textContent.startsWith(specs.ficha[0]));
 if(!abaFichas)return;
 if(tipo==='solicitacao')abaFichas.style.background='#c94b00';
 if(pendentes)abaFichas.append(contadorDePedidos(pendentes));
 if(tipo!=='ficha'&&tipo!=='solicitacao')return;
 const subabas=el('div','');
 subabas.id='subabasFichas';
 subabas.className='subabas-fichas';
 subabas.setAttribute('role','tablist');
 for(const [chave,rotulo] of [['ficha','Fichas'],['solicitacao','Pedidos dos alunos']]){
  const b=el('button',rotulo);
  b.type='button';
  b.setAttribute('role','tab');
  b.setAttribute('aria-selected',String(tipo===chave));
  if(chave==='solicitacao'&&pendentes)b.append(contadorDePedidos(pendentes));
  b.onclick=()=>{if(tipo===chave||salvando)return;editing=null;tipo=chave;$('msg').textContent='';render()};
  subabas.append(b);
 }
 $('acoes').after(subabas);
}

function aposRenderTreino() {
 $('novoRegistroTreino')?.remove();
 marcarPedidosPendentes();
 const textos=current==='Treinos'?TEXTOS_TREINO[tipo]:null;
 if(textos&&ultimaAbaTreino!==tipo&&!fichaPreparada)formularioTreinoAberto=false;
 ultimaAbaTreino=textos?tipo:null;
 if(tipo==='meusAlunos')formularioTreinoAberto=false;
 if(tipo==='solicitacao'){$('form').hidden=true;$('form').style.display='none';$('operacao').hidden=true;return}
 if(textos&&!editing&&!formularioTreinoAberto){
  $('form').hidden=true;
  $('form').style.display='none';
  $('operacao').hidden=true;
  const novo=el('button','+ '+textos.novo);
  novo.id='novoRegistroTreino';
  novo.type='button';
  novo.onclick=tipo==='meusAlunos'?()=>irParaNovaFicha(null):()=>{formularioTreinoAberto=true;$('msg').textContent='';render()};
  $('form').before(novo);
  return;
 }
 if(textos&&!editing){
  const cancelar=el('button','Cancelar');
  cancelar.type='button';
  cancelar.className='botao-secundario';
  cancelar.onclick=()=>{formularioTreinoAberto=false;render()};
  $('salvarFormulario').after(cancelar);
 }
 if(textos){
  $('operacao').textContent=editing?textos.editar:textos.novo;
  if(!editing&&$('salvarFormulario'))$('salvarFormulario').textContent=textos.salvar;
 }
 if(tipo==='instrutor')configurarFormInstrutor();
 if(tipo==='exercicio')configurarFormExercicio();
 if(tipo==='ficha')configurarFormFicha();
}

function configurarFormInstrutor() {
 const cref=$('form').elements.extra_cref;
 if(!cref)return;
 cref.placeholder='000000-G/UF';
 cref.title='Formato 000000-G/UF (G = graduado, P = provisionado)';
 // Situação só aparece ao editar: todo instrutor novo começa ativo.
 if(!editing)$('form').elements.extra_situacao?.closest('label').remove();
 const ajuda=el('p',editing?'Instrutores que saíram da academia devem ser marcados como INATIVO: continuam nas fichas antigas, mas não recebem fichas novas.':'O instrutor é cadastrado como ativo. Para desligá-lo depois, edite e marque como INATIVO.');
 ajuda.className='dica campo-largo';
 $('form').insertBefore(ajuda,$('salvarFormulario'));
}

function configurarFormExercicio() {
 const form=$('form');
 const detalhes=form.elements.acao;
 if(detalhes){
  detalhes.required=false;
  detalhes.placeholder='Opcional: execução, cuidados, variações…';
  detalhes.closest('label').classList.add('campo-largo');
 }
 const musculo=form.elements.extra_musculo;
 if(musculo){
  musculo.insertBefore(new Option('Selecione…',''),musculo.firstChild);
  if(!editing||!TREINO.grupos.includes(editing.campos?.musculo))musculo.value='';
 }
 const equipamentos=data.filter(x=>x.tipo==='equipamento')
  .map(x=>[String(x.id),x.nome+(x.estado==='BLOQUEADO'?' (em manutenção)':'')]);
 const equipamento=criarSelect('extra_equipamentoId',equipamentos,editing?.campos?.equipamentoId||'','Nenhum / peso livre');
 const rotulo=rotulado('Equipamento utilizado',equipamento);
 const dica=el('span','Se o equipamento entrar em manutenção, as fichas avisam o aluno.');
 dica.className='dica';
 rotulo.append(dica);
 form.insertBefore(rotulo,$('salvarFormulario'));
 if(detalhes)form.insertBefore(detalhes.closest('label'),$('salvarFormulario'));
 form.insertBefore(campoDemonstracao(editing?.campos?.demonstracao||''),$('salvarFormulario'));
}

// Demonstração da execução: enviar um arquivo (vai para o servidor na hora) ou colar um link.
function campoDemonstracao(atual) {
 const caixa=el('fieldset','');
 caixa.className='campo-largo campo-demonstracao';
 caixa.append(el('legend','Demonstração da execução (opcional)'));
 const valor=document.createElement('input');
 valor.type='hidden';
 valor.name='extra_demonstracao';
 valor.value=atual;
 const modos=el('div','');
 modos.className='modos-demonstracao';
 const arquivo=document.createElement('input');
 arquivo.type='file';
 arquivo.accept='image/gif,image/png,image/jpeg,image/webp';
 arquivo.setAttribute('aria-label','Arquivo da demonstração');
 arquivo.className='entrada-arquivo-oculta';
 // Área de envio: clique ou arraste a imagem (o input nativo fica escondido dentro dela).
 const zona=document.createElement('label');
 zona.className='zona-arquivo';
 const iconeZona=el('span','⬆');
 iconeZona.className='zona-icone';
 iconeZona.setAttribute('aria-hidden','true');
 const textoZona=el('span','');
 textoZona.className='zona-texto';
 const tituloZona=el('strong','Clique para escolher ou arraste a imagem aqui');
 const formatosZona=el('small','GIF, PNG, JPG ou WEBP · até 5 MB');
 textoZona.append(tituloZona,formatosZona);
 zona.append(arquivo,iconeZona,textoZona);
 zona.ondragover=e=>{e.preventDefault();zona.classList.add('arrastando')};
 zona.ondragleave=()=>zona.classList.remove('arrastando');
 zona.ondrop=e=>{
  e.preventDefault();
  zona.classList.remove('arrastando');
  if(!e.dataTransfer.files.length)return;
  arquivo.files=e.dataTransfer.files;
  arquivo.onchange();
 };
 const link=document.createElement('input');
 link.type='url';
 link.placeholder='https://… (link direto de um GIF ou imagem)';
 link.setAttribute('aria-label','Link da demonstração');
 const situacao=el('span','');
 situacao.className='dica';
 situacao.setAttribute('role','status');
 const previa=el('div','');
 previa.className='previa-demonstracao';
 const img=document.createElement('img');
 img.alt='Prévia da demonstração';
 const remover=botao('Remover',()=>{valor.value='';link.value='';arquivo.value='';tituloZona.textContent='Clique para escolher ou arraste a imagem aqui';mostrar()},'botao-perigo');
 previa.append(img,remover);
 let modo=/^https?:/.test(atual)?'link':'arquivo';
 if(modo==='link')link.value=atual;
 const botoes={arquivo:botao('Enviar arquivo',()=>trocar('arquivo')),link:botao('Colar link',()=>trocar('link'))};
 modos.append(botoes.arquivo,botoes.link);
 function trocar(novo){modo=novo;situacao.textContent='';desenhar()}
 function desenhar(){
  for(const [nome,b] of Object.entries(botoes)){b.setAttribute('aria-pressed',String(nome===modo));b.classList.toggle('botao-secundario',nome!==modo)}
  zona.hidden=modo!=='arquivo';
  link.hidden=modo!=='link';
 }
 function mostrar(){
  previa.hidden=!valor.value;
  if(valor.value)img.src=valor.value;else img.removeAttribute('src');
 }
 img.onerror=()=>{if(valor.value)situacao.textContent='Não foi possível carregar a imagem. Confira se o link aponta direto para um GIF ou imagem.'};
 img.onload=()=>{if(situacao.textContent.startsWith('Não foi possível carregar'))situacao.textContent=''};
 link.oninput=()=>{valor.value=link.value.trim();situacao.textContent='';mostrar()};
 arquivo.onchange=async()=>{
  const escolhido=arquivo.files[0];
  if(!escolhido)return;
  if(escolhido.size>5*1024*1024){situacao.textContent='A imagem pode ter no máximo 5 MB.';arquivo.value='';return}
  const salvar=$('salvarFormulario');
  if(salvar)salvar.disabled=true;
  situacao.textContent='Enviando…';
  tituloZona.textContent=escolhido.name;
  try{
   const envio=new FormData();
   envio.append('arquivo',escolhido);
   const resposta=await fetch('/api/treino/exercicios/demonstracao',{method:'POST',body:envio});
   const corpo=await resposta.json().catch(()=>null);
   if(!resposta.ok||!corpo?.caminho)throw Error(corpo?.erro||'Não foi possível enviar a imagem.');
   valor.value=corpo.caminho;
   link.value='';
   situacao.textContent='Imagem enviada. Salve o exercício para confirmar.';
   mostrar();
  }catch(erro){
   situacao.textContent=erro.message;
   arquivo.value='';
   tituloZona.textContent='Clique para escolher ou arraste a imagem aqui';
  }finally{
   if(salvar)salvar.disabled=false;
  }
 };
 caixa.append(modos,zona,link,situacao,previa,valor);
 desenhar();
 mostrar();
 return caixa;
}

function configurarFormFicha() {
 const form=$('form');
 const salvar=$('salvarFormulario');
 const alunoSelect=form.elements.referencia;
 const titulo=form.elements.nome;
 if(!salvar||!alunoSelect||!titulo)return;
 const preparada=fichaPreparada;
 fichaPreparada=null;
 const emEdicao=editing?.tipo==='ficha';
 const modelo=emEdicao?editing:preparada?.modelo||null;
 const pedido=preparada?.solicitacao||null;
 const renovando=!emEdicao&&!!modelo&&!pedido;

 $('operacao').textContent=emEdicao?'Editar ficha':pedido?'Aprovar pedido de treino':renovando?'Renovar ficha':'Nova ficha de treino';
 if(renovando)salvar.textContent='Salvar nova ficha';
 if(pedido){
  salvar.textContent='Aprovar e criar ficha';
  form.insertBefore(criarInput('extra_solicitacaoId','hidden',String(pedido.id)),salvar);
  const nomeAluno=registroPorId('aluno',pedido.referencia)?.nome||'o aluno';
  const nota=el('p','');
  nota.className='dica campo-largo';
  nota.textContent='Exercícios escolhidos por '+nomeAluno+'. Ajuste séries, repetições, carga e vigência; você pode tirar ou incluir exercícios.'
   +(pedido.detalhe?' Mensagem do aluno: "'+pedido.detalhe+'"':'');
  form.insertBefore(nota,salvar);
 }

 // Aluno: inativos ficam indisponíveis.
 for(const opcao of alunoSelect.options){
  if(!opcao.value)continue;
  const aluno=registroPorId('aluno',opcao.value);
  const inativo=aluno?.estado==='INATIVO';
  opcao.textContent=aluno.nome+(inativo?' · inativo':'');
  opcao.disabled=inativo&&!emEdicao;
 }
 if(!emEdicao){
  if(renovando||pedido){alunoSelect.value=String(modelo.referencia);titulo.value=modelo.nome}
  else if(preparada?.alunoId)alunoSelect.value=String(preparada.alunoId);
 }
 titulo.placeholder='Ex.: Hipertrofia — fase 1';
 // Outras fichas vigentes do aluno: as que repetem algum treino (A, B…) só saem com a escolha do professor.
 const avisoAluno=el('div','');
 avisoAluno.className='dica campo-largo aviso-fichas';
 avisoAluno.setAttribute('role','status');
 const substituir=criarInput('extra_substituir','checkbox','true');
 substituir.checked=renovando; substituir.style.cssText='width:18px;height:18px;min-height:0;padding:0;margin:2px 0 0;flex:none;display:inline-block;accent-color:#c94b00';
 const rotuloSubstituir=document.createElement('label');
 rotuloSubstituir.className='substituir-ficha';
 const textoSubstituir=el('span','');
 rotuloSubstituir.append(substituir,textoSubstituir);
 const atualizarAvisoAluno=()=>{
  const outras=alunoSelect.value?fichasVigentesDoAluno(alunoSelect.value).filter(f=>!emEdicao||f.id!==editing.id):[];
  const escolhidas=new Set([...form.elements].filter(e=>e.name?.startsWith('extra_divisao_')).map(e=>e.value));
  const conflitos=outras.filter(f=>divisoesDaFicha(f).some(d=>escolhidas.has(d)));
  const livres=outras.filter(f=>!conflitos.includes(f));
  const nomes=lista=>lista.map(f=>'"'+f.nome+'" ('+divisoesDaFicha(f).map(d=>'Treino '+d).join(', ')+')').join(', ');
  const partes=[];
  if(livres.length){
   const um=livres.length===1;
   const aviso=el('p','');
   aviso.append(Object.assign(document.createElement('strong'),{textContent:conflitos.length
    ?(um?'Esta outra ficha continua valendo junto com a nova:':'Estas outras fichas continuam valendo junto com a nova:')
    :'Este aluno já tem '+(um?'1 ficha vigente, que continua':livres.length+' fichas vigentes, que continuam')+' valendo junto com esta:'}),
    ' '+livres.map(f=>f.nome.split(' — montado por')[0]+' ('+divisoesDaFicha(f).map(d=>'Treino '+d).join(', ')+')').join(' · '));
   partes.push(aviso);
  }
  if(conflitos.length){
   if(emEdicao)partes.push(el('p','Atenção: '+nomes(conflitos)+' já usa o mesmo treino. Mude as divisões para salvar.'));
   else{
    partes.push(el('p','Este aluno já tem '+nomes(conflitos)+' com o mesmo treino. Escolha qual fica vigente:'));
    textoSubstituir.textContent=' Substituir '+(conflitos.length===1?'essa ficha':'essas fichas')+' — a nova fica vigente no lugar. (Sem marcar, mude as divisões ou mantenha a atual.)';
    partes.push(rotuloSubstituir);
   }
  }
  avisoAluno.replaceChildren(...partes);
  avisoAluno.hidden=!partes.length;
 };
 alunoSelect.addEventListener('change',atualizarAvisoAluno);
 form.addEventListener('change',atualizarAvisoAluno);
 form.addEventListener('click',()=>setTimeout(atualizarAvisoAluno));

 // Instrutor: só ativos (mantém o atual na edição, mesmo inativo).
 // O professor logado já vem como instrutor da ficha nova.
 const sessaoTreino=CesarSessao?.atual();
 const instrutorAtual=modelo?.campos?.instrutorId||(!emEdicao&&sessaoTreino?.perfil==='PROFESSOR'?String(sessaoTreino.id):'');
 const instrutores=data.filter(x=>x.tipo==='instrutor'&&(x.estado!=='INATIVO'||(emEdicao&&String(x.id)===instrutorAtual)))
  .map(x=>[String(x.id),x.nome+' · CREF '+(x.campos?.cref||'')+(x.estado==='INATIVO'?' (inativo)':'')]);
 const instrutor=criarSelect('extra_instrutorId',instrutores,instrutores.some(([id])=>id===instrutorAtual)?instrutorAtual:'',
  instrutores.length?'Selecione…':'Cadastre um instrutor ativo antes');
 instrutor.required=true;

 const objetivo=criarSelect('extra_objetivo',TREINO.objetivos,modelo?.campos?.objetivo||'');
 objetivo.required=true;

 // Vigência: duração em semanas, data específica ou indeterminada.
 const hoje=hojeISO();
 const inicio=criarInput('extra_inicio','date',emEdicao?modelo.campos?.inicio||hoje:hoje,{required:''});
 const escolhida=duracaoDaFicha(modelo);
 const grupoDuracao=document.createElement('fieldset');
 grupoDuracao.className='duracao campo-largo';
 const opcoesDuracao=el('div','');
 opcoesDuracao.className='duracao-opcoes';
 for(const [valor,texto] of TREINO.duracoes){
  const opcao=document.createElement('label');
  opcao.className='duracao-opcao';
  const radio=criarInput('extra_duracao','radio',valor);
  radio.checked=valor===escolhida;
  opcao.append(radio,el('span',texto));
  opcoesDuracao.append(opcao);
 }
 const validade=criarInput('extra_validade','date',emEdicao?modelo.campos?.validade||'':'');
 const rotuloValidade=rotulado('Válida até',validade,'duracao-data');
 const resumoVigencia=el('p','');
 resumoVigencia.className='duracao-resumo';
 resumoVigencia.setAttribute('role','status');
 grupoDuracao.append(el('legend','Por quanto tempo a ficha vale?'),opcoesDuracao,rotuloValidade,resumoVigencia);
 // Na renovação com outra data, mantém o mesmo número de dias a partir de hoje.
 if(renovando&&escolhida==='PERSONALIZADA'&&modelo.campos?.inicio&&modelo.campos?.validade){
  validade.value=somarDias(hoje,diasEntre(modelo.campos.inicio,modelo.campos.validade));
 }
 const atualizarVigencia=()=>{
  const base=inicio.value||hoje;
  const escolha=grupoDuracao.querySelector('input:checked')?.value||String(TREINO.semanasPadrao);
  const personalizada=escolha==='PERSONALIZADA';
  rotuloValidade.hidden=!personalizada;
  validade.disabled=!personalizada;
  validade.required=personalizada;
  const diaSeguinte=somarDias(base,1);
  validade.min=diaSeguinte>hoje?diaSeguinte:hoje;
  validade.max=somarDias(base,TREINO.maximoDias);
  if(escolha==='INDETERMINADA'){
   resumoVigencia.textContent='Vale a partir de '+dataBR(base)+', sem vencimento — até ser substituída por uma nova ficha.';
  }else if(personalizada){
   resumoVigencia.textContent=validade.value&&validade.value>base
    ?'Vale de '+dataBR(base)+' até '+dataBR(validade.value)+' ('+diasEntre(base,validade.value)+' dias).'
    :'Escolha a data final (até '+TREINO.maximoDias+' dias após o início).';
  }else{
   resumoVigencia.textContent='Vale de '+dataBR(base)+' até '+dataBR(somarDias(base,Number(escolha)*7))+' ('+escolha+' semanas).';
  }
 };
 inicio.addEventListener('change',atualizarVigencia);
 grupoDuracao.addEventListener('change',atualizarVigencia);
 validade.addEventListener('input',atualizarVigencia);
 atualizarVigencia();

 const observacoes=document.createElement('textarea');
 observacoes.name='extra_observacoes';
 observacoes.maxLength=1000;
 observacoes.placeholder='Opcional: aquecimento, frequência semanal, cuidados gerais…';
 observacoes.value=modelo?.campos?.observacoes||'';

 const construtor=criarConstrutorExercicios(alunoSelect,modelo);

 for(const elemento of [
  avisoAluno,
  rotulado('Instrutor responsável',instrutor),
  rotulado('Objetivo',objetivo),
  rotulado('Início',inicio),
  grupoDuracao,
  rotulado('Observações gerais',observacoes,'campo-largo'),
  construtor
 ])form.insertBefore(elemento,salvar);
 atualizarAvisoAluno();
}

function criarConstrutorExercicios(alunoSelect,modelo) {
 const itens=(modelo?exerciciosDaFicha(modelo):[]).filter(x=>x.exercicio)
  .map(({id,divisao,series,repeticoes,descanso,carga,obs,duracao})=>({id,divisao,series,repeticoes,descanso,carga,obs,duracao}));

 const grupo=document.createElement('fieldset');
 grupo.className='ficha-construtor';
 grupo.append(el('legend','Exercícios da ficha'));
 const ajuda=el('p','Adicione exercícios do catálogo, escolha a divisão (Treino A, B, C…) e defina os parâmetros. A ordem da lista é a ordem de execução. Até '+TREINO.maximoPorDivisao+' exercícios por divisão.');
 const ids=criarInput('extra_exercicioIds','hidden');

 // Catálogo
 const catalogo=el('div','');
 catalogo.append(el('h4','Catálogo de exercícios'));
 const filtros=el('div','');
 filtros.className='catalogo-filtros';
 const busca=criarInput('','search','',{placeholder:'Buscar exercício','aria-label':'Buscar exercício'});
 const filtroGrupo=criarSelect('',TREINO.grupos,'','Todos os grupos');
 filtroGrupo.setAttribute('aria-label','Filtrar por grupo muscular');
 filtros.append(busca,filtroGrupo);
 const listaCatalogo=document.createElement('ul');
 listaCatalogo.className='catalogo-lista';
 catalogo.append(filtros,listaCatalogo);

 // Prescrição
 const prescricao=el('div','');
 prescricao.append(el('h4','Prescrição'));
 const resumo=el('p','');
 resumo.className='prescricao-resumo';
 resumo.setAttribute('role','status');
 const listaPrescricao=document.createElement('ol');
 listaPrescricao.className='prescricao-lista';
 prescricao.append(resumo,listaPrescricao);

 const colunas=el('div','');
 colunas.className='ficha-colunas';
 colunas.append(catalogo,prescricao);

 grupo.append(ajuda,ids,colunas);

 const selos=exercicio=>{
  const lista=el('span','');
  lista.className='selos';
  const equipamento=equipamentoEmManutencao(exercicio);
  if(equipamento)lista.append(selo(equipamento.nome+' em manutenção','manutencao'));
  return lista;
 };

 function renderCatalogo() {
  const termo=busca.value.trim().toLowerCase();
  const exercicios=data.filter(x=>x.tipo==='exercicio')
   .filter(x=>!filtroGrupo.value||x.campos?.musculo===filtroGrupo.value)
   .filter(x=>!termo||(x.nome+' '+(x.campos?.musculo||'')).toLowerCase().includes(termo))
   .sort((a,b)=>a.nome.localeCompare(b.nome,'pt-BR'));
  listaCatalogo.replaceChildren();
  if(!exercicios.length){
   const vazio=el('li','Nenhum exercício encontrado. Cadastre exercícios na aba "Exercícios".');
   vazio.className='catalogo-vazio';
   listaCatalogo.append(vazio);
   return;
  }
  for(const exercicio of exercicios){
   const item=document.createElement('li');
   const texto=el('div','');
   const equipamento=registroPorId('equipamento',exercicio.campos?.equipamentoId);
   texto.append(el('strong',exercicio.nome),
    el('small',[exercicio.campos?.musculo,equipamento?.nome].filter(Boolean).join(' · ')),
    selos(exercicio));
   const jaAdicionado=itens.some(x=>x.id===String(exercicio.id));
   const adicionar=botao(jaAdicionado?'Adicionado':'Adicionar',()=>{
    const ultimo=itens.at(-1);
    itens.push(ehCardio(exercicio)
     ?{id:String(exercicio.id),divisao:ultimo?.divisao||'A',series:'',repeticoes:'',descanso:'',carga:'',obs:'',duracao:'20'}
     :{id:String(exercicio.id),divisao:ultimo?.divisao||'A',series:'3',repeticoes:'10-12',descanso:'60',carga:'',obs:'',duracao:''});
    renderTudo();
   });
   adicionar.disabled=jaAdicionado;
   adicionar.setAttribute('aria-label',(jaAdicionado?'Já adicionado: ':'Adicionar ')+exercicio.nome);
   item.append(miniaturaExercicio(exercicio),texto,adicionar);
   listaCatalogo.append(item);
  }
 }

 function renderPrescricao() {
  ids.value=itens.map(x=>x.id).join(',');
  listaPrescricao.replaceChildren();
  if(!itens.length){
   const vazio=el('li','Nenhum exercício adicionado ainda.');
   vazio.className='catalogo-vazio';
   listaPrescricao.append(vazio);
  }
  itens.forEach((item,indice)=>{
   const exercicio=registroPorId('exercicio',item.id);
   const linha=document.createElement('li');
   linha.className='prescricao-item';
   const topo=el('div','');
   topo.className='prescricao-item-topo';
   const ordem=el('span',String(indice+1));
   ordem.className='prescricao-ordem';
   const acoes=el('span','');
   acoes.className='prescricao-item-acoes';
   const subir=botao('↑',()=>mover(indice,-1),'botao-secundario');
   subir.disabled=indice===0;
   subir.setAttribute('aria-label','Mover '+exercicio.nome+' para cima');
   const descer=botao('↓',()=>mover(indice,1),'botao-secundario');
   descer.disabled=indice===itens.length-1;
   descer.setAttribute('aria-label','Mover '+exercicio.nome+' para baixo');
   const remover=botao('Remover',()=>{itens.splice(indice,1);renderTudo()},'botao-perigo');
   acoes.append(subir,descer,remover);
   topo.append(ordem,miniaturaExercicio(exercicio,'miniatura-exercicio pequena'),el('strong',exercicio.nome),selos(exercicio),acoes);

   const parametros=el('div','');
   parametros.className='prescricao-parametros';
   const campo=(rotulo,chave,elemento,classe='')=>{
    elemento.addEventListener('input',()=>{item[chave]=elemento.value;if(chave==='divisao')renderResumo()});
    elemento.addEventListener('change',()=>{item[chave]=elemento.value;if(chave==='divisao')renderResumo()});
    parametros.append(rotulado(rotulo,elemento,classe));
   };
   const divisao=criarSelect('extra_divisao_'+item.id,TREINO.divisoes.map(d=>[d,'Treino '+d]),item.divisao,null);
   campo('Divisão','divisao',divisao);
   if(ehCardio(exercicio)){
    campo('Duração (min)','duracao',criarInput('extra_duracaoMinutos_'+item.id,'number',item.duracao||'20',{min:1,max:180,step:1,required:''}));
   }else{
   campo('Séries','series',criarInput('extra_series_'+item.id,'number',item.series,{min:1,max:20,step:1,required:''}));
   campo('Repetições','repeticoes',criarInput('extra_repeticoes_'+item.id,'text',item.repeticoes,
    {required:'',placeholder:'10 ou 8-12',pattern:'\\s*\\d{1,3}\\s*((-|a)\\s*\\d{1,3}\\s*)?',title:'Número (10) ou faixa (8-12)'}));
   campo('Descanso (s)','descanso',criarInput('extra_descansoSegundos_'+item.id,'number',item.descanso,{min:0,max:600,step:5,required:''}));
   campo('Carga (kg)','carga',criarInput('extra_carga_'+item.id,'number',item.carga,{min:0,max:1000,step:'0.5',placeholder:'Opcional'}));
   }
   campo('Observação','obs',criarInput('extra_obs_'+item.id,'text',item.obs,{maxlength:200,placeholder:'Opcional: técnica, método (drop-set, bi-set…)'}),'largo');
   linha.append(topo,parametros);
   listaPrescricao.append(linha);
  });
  renderResumo();
 }

 function renderResumo() {
  const contagem={};
  for(const item of itens)contagem[item.divisao]=(contagem[item.divisao]||0)+1;
  const partes=Object.keys(contagem).sort().map(d=>'Treino '+d+': '+contagem[d]);
  const excedidas=Object.keys(contagem).filter(d=>contagem[d]>TREINO.maximoPorDivisao);
  resumo.classList.toggle('erro',excedidas.length>0);
  resumo.textContent=excedidas.length
   ?'Limite de '+TREINO.maximoPorDivisao+' exercícios excedido em: Treino '+excedidas.join(', Treino ')
   :itens.length?itens.length+' exercício(s) — '+partes.join(' · '):'';
 }

 function mover(indice,direcao) {
  const destino=indice+direcao;
  if(destino<0||destino>=itens.length)return;
  [itens[indice],itens[destino]]=[itens[destino],itens[indice]];
  renderPrescricao();
 }

 function renderTudo(){renderCatalogo();renderPrescricao()}

 busca.addEventListener('input',renderCatalogo);
 filtroGrupo.addEventListener('change',renderCatalogo);
 alunoSelect.addEventListener('change',renderTudo);
 renderTudo();
 return grupo;
}

/* ---------- navegação ---------- */

function irParaNovaFicha(preparo) {
 if(salvando)return;
 fecharDialogoTreino();
 fichaPreparada=preparo;
 formularioTreinoAberto=true;
 // Vindo de outra aba (ex.: Meus alunos), o formulário não deve ser fechado pela troca de aba.
 ultimaAbaTreino='ficha';
 current='Treinos';
 abrirPagina('ficha','cadastro');
 window.scrollTo(0,0);
}

function editarRegistroTreino(registro) {
 if(salvando)return;
 fecharDialogoTreino();
 current='Treinos';
 tipo=registro.tipo;
 editing=registro;
 $('msg').textContent='';
 render();
 window.scrollTo(0,0);
}

async function excluirRegistroTreino(registro,botaoExcluir) {
 if(salvando)return;
 const ok=await CesarSessao.confirmar({titulo:'Excluir '+registro.nome+'?',texto:'Esta ação não pode ser desfeita.',botao:'Excluir',perigo:true});
 if(!ok)return;
 salvando=true;
 botaoExcluir.disabled=true;
 try{
  const resposta=await fetch('/api/treino/'+RECURSOS_TREINO[registro.tipo]+'/'+registro.id,{method:'DELETE'});
  if(!resposta.ok)throw Error((await resposta.json().catch(()=>({}))).erro||'Não foi possível excluir.');
  $('msg').textContent='Registro excluído.';
  await load();
 }catch(erro){
  $('msg').textContent=erro.message;
 }finally{
  salvando=false;
  botaoExcluir.disabled=false;
 }
}

/* ---------- tabela do módulo ---------- */

const COLUNAS_TREINO={
 exercicio:[
  ['Exercício',x=>x.nome],
  ['Grupo muscular',x=>x.campos?.musculo||'—'],
  ['Equipamento',x=>{
   const equipamento=registroPorId('equipamento',x.campos?.equipamentoId);
   if(!equipamento)return 'Peso livre / nenhum';
   const celula=el('span',equipamento.nome+' ');
   if(equipamentoEmManutencao(x))celula.append(selo('Em manutenção','manutencao'));
   return celula;
  }],
  ['Detalhes',x=>x.detalhe||'—']
 ],
 instrutor:[
  ['Instrutor',x=>x.nome],
  ['CREF',x=>x.campos?.cref||'—'],
  ['Especialidade',x=>x.campos?.especialidade||'—'],
  ['Situação',x=>selo(x.estado==='INATIVO'?'INATIVO':'ATIVO',x.estado==='INATIVO'?'inativo':'ativo')],
  ['Fichas vigentes',x=>String(data.filter(f=>f.tipo==='ficha'&&estadoFicha(f)==='VIGENTE'&&f.campos?.instrutorId===String(x.id)).length)]
 ],
 solicitacao:[
  ['Aluno',x=>registroPorId('aluno',x.referencia)?.nome||'#'+x.referencia],
  ['Enviado em',x=>dataBR(x.campos?.criadaEm)],
  ['Professor',x=>registroPorId('instrutor',x.campos?.instrutorId)?.nome||'—'],
  ['Objetivo',x=>x.campos?.objetivo||'—'],
  ['Exercícios',x=>{const itens=exerciciosDaFicha(x);return itens.length+' · '+[...new Set(itens.map(i=>i.divisao))].sort().map(d=>'Treino '+d).join(', ')}],
  ['Situação',x=>seloPedido(x)]
 ],
 meusAlunos:[
  ['Aluno',x=>x.nome],
  ['Fichas vigentes',x=>resumoFichasDoAluno(x)],
  ['Objetivo',x=>x.campos.objetivo||'—'],
  ['Validade',x=>{
   const proxima=x.fichas.filter(f=>f.campos?.validade).sort((a,b)=>a.campos.validade.localeCompare(b.campos.validade))[0];
   return proxima?vigenciaComAviso(proxima,'até '+dataBR(proxima.campos.validade)):'Sem prazo';
  }],
  ['Último treino',x=>textoUltimoTreino(x)],
  ['Situação',x=>seloAluno(x)]
 ],
 ficha:[
  ['Ficha',x=>x.nome],
  ['Aluno',x=>registroPorId('aluno',x.referencia)?.nome||'#'+x.referencia],
  ['Instrutor',x=>registroPorId('instrutor',x.campos?.instrutorId)?.nome||'Não informado'],
  ['Objetivo',x=>x.campos?.objetivo||'—'],
  ['Vigência',x=>vigenciaComAviso(x)],
  ['Exercícios',x=>{
   const total=exerciciosDaFicha(x).length;
   return total+' · '+divisoesDaFicha(x).map(d=>'Treino '+d).join(', ');
  }],
  ['Estado',x=>seloFicha(x)]
 ]
};

const ESTADOS_PEDIDO={PENDENTE:['Aguardando','manutencao'],APROVADA:['Aprovado','vigente'],RECUSADA:['Recusado','vencida'],CANCELADA:['Cancelado','substituida']};
function seloPedido(x){const [texto,classe]=ESTADOS_PEDIDO[x.estado]||[x.estado,'substituida'];return selo(texto,classe)}

/** Pedido do aluno no formato de ficha, com parâmetros iniciais que o professor ajusta antes de aprovar. */
function fichaDoPedido(pedido){
 const campos={...pedido.campos};
 for(const id of String(campos.exercicioIds||'').split(',').filter(Boolean)){
  if(ehCardio(registroPorId('exercicio',id)))campos['duracaoMinutos_'+id]='20';
  else{campos['series_'+id]='3';campos['repeticoes_'+id]='10-12';campos['descansoSegundos_'+id]='60'}
 }
 delete campos.inicio;delete campos.validade;delete campos.duracao;
 const aluno=registroPorId('aluno',pedido.referencia)?.nome?.split(' ')[0]||'aluno';
 return {...pedido,tipo:'ficha',nome:(campos.objetivo||'Treino')+' — montado por '+aluno,campos};
}

/** Popup de confirmação com um ✓ animado (aprovar pedido, salvar ficha, recusar). */
function mostrarConfirmacaoTreino(titulo,texto,icone='✓',classe='ok'){
 fecharDialogoTreino();
 CesarSessao.avisar(titulo,texto,{tipo:classe==='recusa'?'erro':'ok'});
}

/** Recusa com o motivo digitado num popup (o aluno lê esse texto na Minha área). */
function recusarPedido(pedido){
 const aluno=registroPorId('aluno',pedido.referencia)?.nome||'o aluno';
 const motivo=document.createElement('textarea');
 motivo.maxLength=300;
 motivo.rows=4;
 motivo.placeholder='Ex.: inclua um exercício de pernas; vamos conversar sobre a sua dor no ombro…';
 motivo.className='motivo-recusa';
 const erro=el('p','');
 erro.className='dica';
 erro.style.color='#b00020';
 const confirmar=botao('Recusar pedido',()=>enviarRecusa(pedido,motivo,erro,confirmar),'botao-perigo');
 abrirDialogoTreino('Recusar pedido de '+aluno,'Explique o motivo: o aluno vê esta mensagem na Minha área.',[motivo,erro],[confirmar]);
 motivo.focus();
}

async function enviarRecusa(pedido,campoMotivo,erro,botaoRecusar){
 const motivo=campoMotivo.value.trim();
 if(!motivo){erro.textContent='Escreva o motivo da recusa.';campoMotivo.focus();return}
 botaoRecusar.disabled=true;
 try{
  const sessao=CesarSessao?.atual();
  const resposta=await fetch('/api/treino/solicitacoes/'+pedido.id+'/recusa',{method:'POST',headers:{'Content-Type':'application/json'},
   body:JSON.stringify({instrutorId:sessao?.perfil==='PROFESSOR'?sessao.id:null,motivo})});
  if(!resposta.ok)throw Error((await resposta.json().catch(()=>({}))).erro||'Não foi possível recusar.');
  $('msg').textContent='';
  await load();
  mostrarConfirmacaoTreino('Pedido recusado','O aluno verá o motivo na Minha área e poderá montar outro pedido.','✕','recusa');
 }catch(e){
  erro.textContent=e.message;
  botaoRecusar.disabled=false;
 }
}

function acoesDoPedido(pedido){
 if(pedido.estado!=='PENDENTE')return [];
 const recusar=botao('Recusar',()=>recusarPedido(pedido),'botao-perigo');
 return [botao('Aprovar',()=>irParaNovaFicha({modelo:fichaDoPedido(pedido),solicitacao:pedido})),recusar];
}

/* ---------- Meus alunos: uma linha por aluno, só para consulta ---------- */
const SITUACOES_ALUNO={VENCIDA:['Ficha vencida','vencida'],NUNCA:['Nunca treinou','vencida'],SUMIDO:['Sumido','manutencao'],EM_DIA:['Em dia','vigente']};
const ORDEM_SITUACAO_ALUNO={VENCIDA:0,NUNCA:1,SUMIDO:2,EM_DIA:3};
function seloAluno(x){const [texto,classe]=SITUACOES_ALUNO[x.estado];return selo(texto,classe)}

// Célula curta: com uma ficha, o nome; com várias, a quantidade e as divisões. Os nomes ficam no Ver.
function resumoFichasDoAluno(x){
 const divisoes=[...new Set(x.fichas.flatMap(divisoesDaFicha))].sort();
 const textoDivisoes=(divisoes.length>1?'Treinos '+divisoes.slice(0,-1).join(', ')+' e '+divisoes.at(-1):'Treino '+divisoes[0]);
 const celula=el('span',x.fichas.length===1?x.fichas[0].nome:x.fichas.length+' fichas');
 const detalhe=el('span',textoDivisoes);
 detalhe.className='celula-secundaria';
 // Nomes escondidos só para a busca por nome da ficha continuar funcionando.
 const nomes=el('span',' '+x.fichas.map(f=>f.nome).join(' '));
 nomes.hidden=true;
 celula.append(detalhe,nomes);
 return celula;
}

/** Alunos com ficha vigente (ou vencida) prescrita pelo professor, agrupando as fichas de cada um. */
function alunosDoProfessor(professor){
 const porAluno=new Map();
 for(const f of data.filter(x=>x.tipo==='ficha'&&x.estado!=='SUBSTITUIDA'&&x.campos?.instrutorId===professor)){
  const chave=String(f.referencia);
  if(!porAluno.has(chave))porAluno.set(chave,[]);
  porAluno.get(chave).push(f);
 }
 return [...porAluno].map(([id,fichas])=>{
  const ultimo=fichas.map(f=>f.campos?.ultimoTreino).filter(Boolean).sort().at(-1)||null;
  const estado=fichas.some(f=>estadoFicha(f)==='VENCIDA')?'VENCIDA':!ultimo?'NUNCA':diasEntre(ultimo,hojeISO())>=7?'SUMIDO':'EM_DIA';
  return {tipo:'meusAlunos',id:Number(id),referencia:Number(id),nome:registroPorId('aluno',id)?.nome||'#'+id,
   fichas:fichas.sort((a,b)=>divisoesDaFicha(a).join().localeCompare(divisoesDaFicha(b).join())),estado,
   campos:{ultimoTreino:ultimo,objetivo:[...new Set(fichas.map(f=>f.campos?.objetivo).filter(Boolean))].join(', ')}};
 });
}

/** Ver do aluno em "Meus alunos": fichas, frequência e últimos treinos, sem ações de edição. */
async function verAlunoDoProfessor(x){
 const aluno=registroPorId('aluno',x.referencia);
 const frequencia=el('div','');
 frequencia.append(el('p','Carregando frequência…'));
 const fichas=el('div','');
 fichas.append(el('h3','Fichas vigentes ('+x.fichas.length+')'));
 const lista=document.createElement('ul');
 lista.className='lista-informativa';
 for(const f of x.fichas){
  const li=document.createElement('li');
  const texto=el('span',f.nome);
  const detalhe=el('span',divisoesDaFicha(f).map(d=>'Treino '+d).join(', ')+' · '+exerciciosDaFicha(f).length+' exercício(s) · '+textoVigencia(f));
  detalhe.className='celula-secundaria';
  texto.append(detalhe);
  li.append(texto,seloVencendo(f)||seloFicha(f));
  lista.append(li);
 }
 fichas.append(lista);
 const anteriores=data.filter(f=>f.tipo==='ficha'&&String(f.referencia)===String(x.referencia)&&f.estado==='SUBSTITUIDA').length;
 if(anteriores)fichas.append(el('p',anteriores+' ficha(s) anterior(es) no histórico (aba Fichas).','dica'));
 abrirDialogoTreino(x.nome,'Aluno',[
  listaDeDados([
   ['Situação',seloAluno(x)],
   ['Objetivo',x.campos.objetivo||'—'],
   ['Restrições físicas',aluno?.campos?.restricoes||'Nenhuma informada']
  ]),
  frequencia,
  fichas
 ]);
 try{
  const resposta=await fetch('/api/treino/alunos/'+x.referencia+'/treinos');
  if(!resposta.ok)throw Error();
  const {resumo,registros}=await resposta.json();
  const hoje=hojeISO();
  const ultimos30=registros.filter(r=>diasEntre(r.data,hoje)<30).length;
  const conteudo=[el('h3','Frequência'),listaDeDados([
   ['Último treino',textoUltimoTreino(x)],
   ['Nesta semana',resumo.naSemana+(resumo.naSemana===1?' treino':' treinos')],
   ['Últimos 30 dias',ultimos30+(ultimos30===1?' treino':' treinos')+' (média de '+(ultimos30/30*7).toLocaleString('pt-BR',{maximumFractionDigits:1})+' por semana)'],
   ['Próximo treino sugerido',resumo.proximaDivisao?'Treino '+resumo.proximaDivisao:'—']
  ])];
  if(registros.length){
   conteudo.push(el('h3','Últimos treinos'));
   const ul=document.createElement('ul');
   ul.className='lista-informativa';
   for(const r of registros.slice(0,5)){
    const nomes=r.itens.map(i=>{
     const ex=registroPorId('exercicio',i.exercicioId);
     return (ex?.nome||'Exercício')+(i.carga!=null?' '+String(i.carga).replace('.',',')+' kg':'');
    });
    const li=document.createElement('li');
    const texto=el('span',dataBR(r.data)+' · Treino '+r.divisao);
    const detalhe=el('span',nomes.join(' · ')+(r.observacao?' — "'+r.observacao+'"':''));
    detalhe.className='celula-secundaria';
    texto.append(detalhe);
    li.append(texto);
    ul.append(li);
   }
   conteudo.push(ul);
  }
  frequencia.replaceChildren(...conteudo);
 }catch{
  frequencia.replaceChildren(el('p','Não foi possível carregar a frequência.'));
 }
}

// Frequência do aluno: data do último treino registrado e há quantos dias foi.
function textoUltimoTreino(ficha) {
 const ultimo=ficha.campos?.ultimoTreino;
 if(!ultimo)return selo('Nunca registrou','vencida');
 const dias=diasEntre(ultimo,hojeISO());
 const texto=dataBR(ultimo)+(dias===0?' (hoje)':dias===1?' (ontem)':' ('+dias+' dias)');
 return dias>=7?(()=>{const s=el('span',texto+' ');s.append(selo('Sumido','vencida'));return s})():texto;
}

function textoDaCelula(valor){return typeof valor==='string'?valor:valor.textContent}

// Ao voltar das abas de Treinos, devolve o cabeçalho padrão antes de a tela principal ajustá-lo.
function restaurarCabecalhoAoSairDoTreino() {
 const tabela=$('tabelaRegistros');
 if(current==='Treinos'&&COLUNAS_TREINO[tipo])return;
 if(cabecalhoOriginalTabela===null)cabecalhoOriginalTabela=tabela.tHead.innerHTML;
 if(tabela.classList.contains('tabela-treino')){
  tabela.tHead.innerHTML=cabecalhoOriginalTabela;
  tabela.classList.remove('tabela-treino');
 }
}

function renderizarTabelaTreino() {
 const tabela=$('tabelaRegistros');
 const cabecalho=tabela.tHead;
 if(cabecalhoOriginalTabela===null)cabecalhoOriginalTabela=cabecalho.innerHTML;
 const colunas=current==='Treinos'?COLUNAS_TREINO[tipo]:null;
 if(!colunas){
  const paginacao=document.getElementById('paginacaoTreino');
  if(paginacao)paginacao.style.display='none';
  renderizarFiltrosTreino(false);
  return;
 }
 renderizarFiltrosTreino(Boolean(FILTROS_TREINO[tipo]));
 tabela.classList.add('tabela-treino');
 const ordemEstado={VIGENTE:0,VENCIDA:1,'SUBSTITUÍDA':2};
 const consulta=$('busca').value.trim().toLowerCase();
 const linhas=registrosDaAbaTreino().filter(passaNosFiltros)
  .sort((a,b)=>tipo==='solicitacao'?(a.estado==='PENDENTE'?0:1)-(b.estado==='PENDENTE'?0:1)||b.id-a.id
   :tipo==='meusAlunos'?(ORDEM_SITUACAO_ALUNO[a.estado]-ORDEM_SITUACAO_ALUNO[b.estado])||a.nome.localeCompare(b.nome,'pt-BR')
   :tipo==='ficha'
   ?(ordemEstado[estadoFicha(a)]??3)-(ordemEstado[estadoFicha(b)]??3)||b.id-a.id
   :a.nome.localeCompare(b.nome,'pt-BR'))
  .map(x=>({x,celulas:colunas.map(([,valor])=>valor(x))}))
  .filter(({celulas})=>!consulta||celulas.map(textoDaCelula).join(' ').toLowerCase().includes(consulta));
 // Instrutores: como em Alunos, mostra só os 10 primeiros; a busca encontra os demais.
 const cortado=tipo==='instrutor'&&linhas.length>10;
 if(cortado)linhas.length=10;
 const paginado=tipo!=='instrutor';
 const total=linhas.length;
 const totalPaginas=Math.max(1,Math.ceil(total/POR_PAGINA_TREINO));
 const chave=[tipo,consulta,JSON.stringify(filtrosTreino[tipo]||{})].join('|');
 if(chavePaginaTreino!==chave){chavePaginaTreino=chave;paginaTreino=0}
 paginaTreino=Math.min(paginaTreino,totalPaginas-1);
 if(paginado)linhas.splice(0,paginaTreino*POR_PAGINA_TREINO);
 if(paginado&&linhas.length>POR_PAGINA_TREINO)linhas.length=POR_PAGINA_TREINO;
 renderizarPaginacaoTreino(tabela,paginado&&total>POR_PAGINA_TREINO,totalPaginas,total);

 const tr=document.createElement('tr');
 for(const [titulo] of colunas)tr.append(el('th',titulo));
 tr.append(el('th','Ações'));
 cabecalho.replaceChildren(tr);

 $('rows').replaceChildren(...linhas.map(({x,celulas})=>{
  const linha=document.createElement('tr');
  for(const celula of celulas){
   const td=document.createElement('td');
   td.append(celula);
   linha.append(td);
  }
  const acoes=document.createElement('td');
  acoes.append(botao('Ver',()=>verRegistroTreino(x)));
  if(x.tipo==='meusAlunos'){
   // Só consulta: a ficha em si se edita na aba Fichas.
  }else if(x.tipo==='solicitacao'){
   acoes.append(...acoesDoPedido(x));
  }else if(x.tipo==='ficha'){
   if(x.estado!=='SUBSTITUIDA')acoes.append(botao('Editar',()=>editarRegistroTreino(x)));
   acoes.append(botao('Renovar',()=>irParaNovaFicha({modelo:x}),'botao-secundario'));
   // Só fichas substituídas podem ser excluídas; a vigente se edita ou se substitui.
   if(x.estado==='SUBSTITUIDA'){
    const excluir=botao('Excluir',()=>excluirRegistroTreino(x,excluir),'botao-perigo');
    acoes.append(excluir);
   }
  }else{
   acoes.append(botao('Editar',()=>editarRegistroTreino(x)));
   const excluir=botao('Excluir',()=>excluirRegistroTreino(x,excluir),'botao-perigo');
   acoes.append(excluir);
  }
  linha.append(acoes);
  return linha;
 }));

 tabela.hidden=!linhas.length;
 const textos=TEXTOS_TREINO[tipo];
 $('tituloLista').textContent=textos.titulo;
 $('rotuloBusca').textContent=textos.busca;
 $('busca').placeholder=textos.dica;
 const filtrando=Object.values(filtrosTreino[tipo]||{}).some(Boolean);
 $('estadoBusca').textContent=cortado?'Exibindo até 10 resultados. Refine a busca se precisar.'
  :linhas.length?'':consulta||filtrando?textos.semResultado:textos.vazio;
 $('indicadores').replaceChildren(...indicadoresTreino().map(([rotulo,valor])=>el('strong',rotulo+': '+valor)));
}

// Filtros de cada aba: rótulo, opções (montadas na hora, a partir dos dados atuais) e o teste de cada registro.
const situacoesFicha=[['VIGENTE','Vigente'],['VENCIDA','Vencida'],['SUBSTITUIDA','Substituída']];
const FILTRO_INSTRUTOR_DA_FICHA={chave:'instrutor',rotulo:'Instrutor',
 opcoes:()=>data.filter(x=>x.tipo==='instrutor').sort((a,b)=>a.nome.localeCompare(b.nome,'pt-BR')).map(i=>[String(i.id),i.nome]),
 testa:(x,v)=>x.campos?.instrutorId===v};
const FILTRO_OBJETIVO={chave:'objetivo',rotulo:'Objetivo',opcoes:()=>TREINO.objetivos.map(o=>[o,o]),testa:(x,v)=>x.campos?.objetivo===v};
const FILTROS_TREINO={
 exercicio:[
  {chave:'grupo',rotulo:'Grupo muscular',opcoes:()=>TREINO.grupos.map(g=>[g,g]),testa:(x,v)=>x.campos?.musculo===v},
  {chave:'equipamento',rotulo:'Equipamento',
   opcoes:()=>[['nenhum','Peso livre / nenhum'],...data.filter(x=>x.tipo==='equipamento').sort((a,b)=>a.nome.localeCompare(b.nome,'pt-BR')).map(e=>[String(e.id),e.nome])],
   testa:(x,v)=>v==='nenhum'?!x.campos?.equipamentoId:x.campos?.equipamentoId===v}
 ],
 instrutor:[
  {chave:'situacao',rotulo:'Situação',opcoes:()=>[['ATIVO','Ativo'],['INATIVO','Inativo']],testa:(x,v)=>(x.estado==='INATIVO'?'INATIVO':'ATIVO')===v},
  {chave:'especialidade',rotulo:'Especialidade',
   opcoes:()=>[...new Set(data.filter(x=>x.tipo==='instrutor').map(x=>x.campos?.especialidade?.trim()).filter(Boolean))].sort((a,b)=>a.localeCompare(b,'pt-BR')).map(e=>[e,e]),
   testa:(x,v)=>x.campos?.especialidade?.trim()===v}
 ],
 ficha:[
  {chave:'situacao',rotulo:'Situação',opcoes:()=>situacoesFicha,testa:(x,v)=>x.estado===v},
  FILTRO_INSTRUTOR_DA_FICHA,
  FILTRO_OBJETIVO
 ],
 solicitacao:[
  {chave:'situacao',rotulo:'Situação',opcoes:()=>Object.entries(ESTADOS_PEDIDO).map(([v,[t]])=>[v,t]),testa:(x,v)=>x.estado===v},
  FILTRO_OBJETIVO
 ],
 meusAlunos:[
  {chave:'situacao',rotulo:'Situação',opcoes:()=>Object.entries(SITUACOES_ALUNO).map(([v,[t]])=>[v,t]),testa:(x,v)=>x.estado===v},
  {chave:'objetivo',rotulo:'Objetivo',opcoes:()=>TREINO.objetivos.map(o=>[o,o]),testa:(x,v)=>x.fichas.some(f=>f.campos?.objetivo===v)}
 ]
};

function passaNosFiltros(x) {
 const escolhidos=filtrosTreino[tipo]||{};
 return (FILTROS_TREINO[tipo]||[]).every(f=>!escolhidos[f.chave]||f.testa(x,escolhidos[f.chave]));
}

// Selects ao lado da busca, conforme a aba.
function renderizarFiltrosTreino(visivel) {
 let filtros=document.getElementById('filtrosTreino');
 if(!visivel){
  if(filtros)filtros.hidden=true;
  return;
 }
 if(!filtros){
  const rotuloBusca=$('busca').closest('label');
  const barra=el('div','');
  barra.className='barra-busca';
  rotuloBusca.before(barra);
  filtros=el('div','');
  filtros.id='filtrosTreino';
  filtros.className='filtros-treino';
  barra.append(rotuloBusca,filtros);
 }
 filtros.hidden=false;
 const escolhidos=filtrosTreino[tipo];
 const selects=FILTROS_TREINO[tipo].map(f=>{
  const opcoes=f.opcoes();
  // Uma opção que deixou de existir (ex.: equipamento excluído) volta para "Todos".
  if(escolhidos[f.chave]&&!opcoes.some(([valor])=>valor===escolhidos[f.chave]))escolhidos[f.chave]='';
  return criarFiltro(f.rotulo,f.chave,[['','Todos'],...opcoes]);
 });
 const limpar=botao('Limpar filtros',()=>{filtrosTreino[tipo]={};renderizarTabelaTreino()},'botao-secundario');
 limpar.hidden=!Object.values(escolhidos).some(Boolean);
 filtros.replaceChildren(...selects,limpar);
}

function criarFiltro(rotulo,chave,opcoes) {
 const escolhidos=filtrosTreino[tipo];
 const label=el('label',rotulo);
 const select=document.createElement('select');
 for(const [valor,texto] of opcoes)select.append(new Option(texto,valor));
 select.value=escolhidos[chave]||'';
 select.onchange=()=>{escolhidos[chave]=select.value;renderizarTabelaTreino()};
 if(escolhidos[chave])select.classList.add('filtro-ativo');
 label.append(select);
 return label;
}

// Meus alunos: a ficha atual (vigente ou vencida) de cada aluno prescrita pelo professor logado.
function registrosDaAbaTreino() {
 const sessaoAtual=CesarSessao?.atual();
 const professor=String(sessaoAtual?.id);
 if(tipo==='solicitacao')return data.filter(x=>x.tipo==='solicitacao'&&(sessaoAtual?.perfil!=='PROFESSOR'||x.campos?.instrutorId===professor));
 if(tipo!=='meusAlunos')return data.filter(x=>x.tipo===tipo);
 return alunosDoProfessor(professor);
}

function renderizarPaginacaoTreino(tabela,visivel,totalPaginas,total) {
 let paginacao=document.getElementById('paginacaoTreino');
 if(!paginacao){
  paginacao=el('div','');
  paginacao.id='paginacaoTreino';
  paginacao.className='paginacao-treino';
  paginacao.style.cssText='gap:12px;align-items:center;margin-top:12px';
  tabela.parentElement.insertAdjacentElement('afterend',paginacao);
 }
 paginacao.style.display=visivel?'flex':'none';
 if(!visivel){paginacao.replaceChildren();return}
 const inicio=paginaTreino*POR_PAGINA_TREINO+1;
 const fim=Math.min(total,inicio+POR_PAGINA_TREINO-1);
 const anterior=botao('Anterior',()=>{paginaTreino--;renderizarTabelaTreino()},'botao-secundario');
 anterior.disabled=paginaTreino===0;
 const proxima=botao('Próxima',()=>{paginaTreino++;renderizarTabelaTreino()},'botao-secundario');
 proxima.disabled=paginaTreino>=totalPaginas-1;
 const info=el('span','Página '+(paginaTreino+1)+' de '+totalPaginas+' · '+inicio+'–'+fim+' de '+total);
 info.setAttribute('aria-live','polite');
 paginacao.replaceChildren(anterior,info,proxima);
}

function indicadoresTreino() {
 if(tipo==='solicitacao'){
  const pedidos=registrosDaAbaTreino();
  return [['Aguardando resposta',pedidos.filter(p=>p.estado==='PENDENTE').length],['Aprovados',pedidos.filter(p=>p.estado==='APROVADA').length],['Recusados',pedidos.filter(p=>p.estado==='RECUSADA').length]];
 }
 if(tipo==='meusAlunos'){
  const alunos=registrosDaAbaTreino();
  return [['Alunos',alunos.length],['Em dia',alunos.filter(a=>a.estado==='EM_DIA').length],['Com ficha vencida',alunos.filter(a=>a.estado==='VENCIDA').length],['Sem treinar há 7+ dias',alunos.filter(a=>a.estado==='SUMIDO'||a.estado==='NUNCA').length]];
 }
 if(tipo==='exercicio'){
  const exercicios=data.filter(x=>x.tipo==='exercicio');
  return [['Exercícios',exercicios.length],['Com equipamento em manutenção',exercicios.filter(equipamentoEmManutencao).length]];
 }
 if(tipo==='instrutor'){
  const instrutores=data.filter(x=>x.tipo==='instrutor');
  return [['Ativos',instrutores.filter(x=>x.estado!=='INATIVO').length],['Inativos',instrutores.filter(x=>x.estado==='INATIVO').length]];
 }
 const fichas=data.filter(x=>x.tipo==='ficha');
 const alunosAtivos=data.filter(x=>x.tipo==='aluno'&&x.estado!=='INATIVO');
 const comFichaVigente=new Set(fichas.filter(f=>estadoFicha(f)==='VIGENTE').map(f=>String(f.referencia)));
 return [
  ['Vigentes',fichas.filter(f=>estadoFicha(f)==='VIGENTE').length],
  ['Vencidas',fichas.filter(f=>estadoFicha(f)==='VENCIDA').length],
  ['Alunos ativos sem ficha vigente',alunosAtivos.filter(a=>!comFichaVigente.has(String(a.id))).length]
 ];
}

/* ---------- visualização (diálogo) ---------- */

function fecharDialogoTreino(){const d=$('dialogoTreino');if(d?.open)d.close()}

function abrirDialogoTreino(titulo,subtitulo,conteudo,acoes=[]) {
 let dialogo=$('dialogoTreino');
 if(!dialogo){
  dialogo=document.createElement('dialog');
  dialogo.id='dialogoTreino';
  dialogo.setAttribute('aria-labelledby','dialogoTreinoTitulo');
  dialogo.addEventListener('click',evento=>{if(evento.target===dialogo)dialogo.close()});
  document.body.append(dialogo);
 }
 const cabecalho=el('div','');
 cabecalho.className='dialogo-cabecalho';
 const textos=el('div','');
 const h=el('h2',titulo);
 h.id='dialogoTreinoTitulo';
 textos.append(h);
 if(subtitulo)textos.append(subtitulo instanceof Node?subtitulo:el('p',subtitulo));
 const fechar=botao('Fechar',()=>dialogo.close(),'botao-secundario nao-imprimir');
 cabecalho.append(textos,fechar);
 const corpo=el('div','');
 corpo.className='dialogo-corpo';
 corpo.append(...conteudo);
 const rodape=el('div','');
 rodape.className='dialogo-rodape nao-imprimir';
 rodape.append(...acoes);
 dialogo.replaceChildren(cabecalho,corpo,...(acoes.length?[rodape]:[]));
 if(!dialogo.open)dialogo.showModal();
}

function listaDeDados(pares) {
 const dl=document.createElement('dl');
 dl.className='ficha-resumo';
 for(const [rotulo,valor] of pares){
  const grupo=el('div','');
  const dd=document.createElement('dd');
  dd.append(valor instanceof Node?valor:String(valor??'—'));
  grupo.append(el('dt',rotulo),dd);
  dl.append(grupo);
 }
 return dl;
}

function verRegistroTreino(registro) {
 if(registro.tipo==='ficha')return verFicha(registro);
 if(registro.tipo==='meusAlunos')return verAlunoDoProfessor(registro);
 if(registro.tipo==='solicitacao'){
  const porDivisao=el('div','');
  const itens=exerciciosDaFicha(registro);
  for(const divisao of [...new Set(itens.map(i=>i.divisao))].sort()){
   porDivisao.append(el('h3','Treino '+divisao));
   const lista=document.createElement('ul');
   for(const item of itens.filter(i=>i.divisao===divisao)){
    const li=el('li',(item.exercicio?.nome||'Exercício removido')+(item.exercicio?.campos?.musculo?' · '+item.exercicio.campos.musculo:''));
    lista.append(li);
   }
   porDivisao.append(lista);
  }
  const ficha=registro.campos?.fichaId?registroPorId('ficha',registro.campos.fichaId):null;
  return abrirDialogoTreino('Pedido de '+(registroPorId('aluno',registro.referencia)?.nome||'aluno'),'Pedido de treino',[
   listaDeDados([
    ['Situação',seloPedido(registro)],
    ['Enviado em',dataBR(registro.campos?.criadaEm)],
    ['Professor',registroPorId('instrutor',registro.campos?.instrutorId)?.nome||'—'],
    ['Objetivo',registro.campos?.objetivo||'—'],
    ...(registro.campos?.respondidaEm?[['Respondido em',dataBR(registro.campos.respondidaEm)]]:[]),
    ...(ficha?[['Ficha criada',ficha.nome]]:[])
   ]),
   ...(registro.detalhe?[notaFicha('Mensagem do aluno: '+registro.detalhe)]:[]),
   ...(registro.campos?.resposta?[notaFicha('Motivo da recusa: '+registro.campos.resposta,'alerta')]:[]),
   porDivisao
  ],acoesDoPedido(registro));
 }
 if(registro.tipo==='exercicio'){
  const equipamento=registroPorId('equipamento',registro.campos?.equipamentoId);
  const emFichas=data.filter(f=>f.tipo==='ficha'&&estadoFicha(f)==='VIGENTE'&&exerciciosDaFicha(f).some(x=>x.id===String(registro.id))).length;
  const equipamentoCelula=el('span',equipamento?equipamento.nome+' ':'Peso livre / nenhum');
  if(equipamentoEmManutencao(registro))equipamentoCelula.append(selo('Em manutenção','manutencao'));
  const comAnimacao=CesarExecucao.tem(registro);
  return abrirDialogoTreino(registro.nome,'Exercício',[
   ...(comAnimacao?[CesarExecucao.figura(registro)]:[]),
   listaDeDados([
    ['Grupo muscular',registro.campos?.musculo],
    ['Equipamento',equipamentoCelula],
    ['Em fichas vigentes',emFichas]
   ]),
   ...(registro.detalhe&&!comAnimacao?[notaFicha(registro.detalhe)]:[])
  ],[botao('Editar',()=>editarRegistroTreino(registro))]);
 }
 const fichas=data.filter(f=>f.tipo==='ficha'&&estadoFicha(f)==='VIGENTE'&&f.campos?.instrutorId===String(registro.id));
 const lista=document.createElement('ul');
 for(const ficha of fichas)lista.append(el('li',ficha.nome+' — '+(registroPorId('aluno',ficha.referencia)?.nome||'#'+ficha.referencia)));
 abrirDialogoTreino(registro.nome,'Instrutor',[
  listaDeDados([
   ['CREF',registro.campos?.cref],
   ['Especialidade',registro.campos?.especialidade||'—'],
   ['Telefone',registro.campos?.telefone||'—'],
   ['Situação',selo(registro.estado==='INATIVO'?'INATIVO':'ATIVO',registro.estado==='INATIVO'?'inativo':'ativo')]
  ]),
  CesarSessao.blocoAcesso('PROFESSOR',registro.id),
  el('h3','Fichas vigentes ('+fichas.length+')'),
  fichas.length?lista:el('p','Nenhuma ficha vigente sob responsabilidade deste instrutor.')
 ],[botao('Editar',()=>editarRegistroTreino(registro))]);
}

function notaFicha(texto,classe='') {
 const p=el('p',texto);
 p.className=('ficha-nota '+classe).trim();
 return p;
}

function verFicha(ficha) {
 const aluno=registroPorId('aluno',ficha.referencia);
 const instrutor=registroPorId('instrutor',ficha.campos?.instrutorId);
 const exercicios=exerciciosDaFicha(ficha);
 const conteudo=[listaDeDados([
  ['Aluno',aluno?.nome||'#'+ficha.referencia],
  ['Instrutor',instrutor?instrutor.nome+' · CREF '+(instrutor.campos?.cref||''):'Não informado'],
  ['Objetivo',ficha.campos?.objetivo||'—'],
  ['Vigência',textoVigencia(ficha)],
  ['Situação',seloFicha(ficha)]
 ])];
 if(estadoFicha(ficha)==='VENCIDA')conteudo.push(notaFicha('Esta ficha está vencida. Use "Renovar" para gerar a próxima a partir dela.','alerta'));
 const manutencao=[...new Set(exercicios.map(x=>equipamentoEmManutencao(x.exercicio)?.nome).filter(Boolean))];
 if(manutencao.length)conteudo.push(notaFicha('Equipamento em manutenção: '+manutencao.join(', ')+'. Combine uma alternativa com o instrutor.','alerta'));
 if(ficha.campos?.observacoes)conteudo.push(notaFicha('Observações: '+ficha.campos.observacoes));

 for(const divisao of divisoesDaFicha(ficha)){
  const secao=el('div','');
  secao.className='ficha-divisao';
  const doTreino=exercicios.filter(x=>x.divisao===divisao);
  secao.append(el('h3','Treino '+divisao+' · '+doTreino.length+' exercício(s)'));
  const tabela=document.createElement('table');
  const cab=document.createElement('tr');
  for(const titulo of ['#','Exercício','Séries','Repetições / tempo','Descanso','Carga','Observação'])cab.append(el('th',titulo));
  const thead=document.createElement('thead');
  thead.append(cab);
  const tbody=document.createElement('tbody');
  doTreino.forEach((item,indice)=>{
   const tr=document.createElement('tr');
   const nome=el('span',item.exercicio?.nome||'Exercício removido');
   const grupo=el('span',item.exercicio?.campos?.musculo||'');
   grupo.className='celula-secundaria';
   nome.append(grupo);
   if(CesarExecucao.tem(item.exercicio))nome.append(CesarExecucao.botao(item.exercicio));
   const equipamento=equipamentoEmManutencao(item.exercicio);
   if(equipamento)nome.append(' ',selo('Em manutenção','manutencao'));
   const celulas=item.duracao
    ?[String(indice+1),nome,'—',item.duracao+' min',item.descanso&&item.descanso!=='0'?item.descanso+' s':'—','—',item.obs||'—']
    :[String(indice+1),nome,item.series,item.repeticoes,item.descanso?item.descanso+' s':'—',item.carga?item.carga+' kg':'—',item.obs||'—'];
   for(const celula of celulas){const td=document.createElement('td');td.append(celula);tr.append(td)}
   tbody.append(tr);
  });
  tabela.append(thead,tbody);
  const rolagem=el('div','');
  rolagem.className='rolagem';
  rolagem.append(tabela);
  secao.append(rolagem);
  conteudo.push(secao);
 }
 if(!exercicios.length)conteudo.push(el('p','Esta ficha não tem exercícios.'));

 const historico=historicoDeFichas(ficha.referencia,ficha.id);
 if(historico)conteudo.push(historico);

 const acoes=[botao('Imprimir',()=>window.print(),'botao-secundario')];
 if(ficha.estado!=='SUBSTITUIDA')acoes.push(botao('Editar',()=>editarRegistroTreino(ficha)));
 acoes.push(botao('Renovar',()=>irParaNovaFicha({modelo:ficha})));
 abrirDialogoTreino(ficha.nome,'Ficha de treino',conteudo,acoes);
}

function historicoDeFichas(alunoId,excetoId=null) {
 const fichas=data.filter(x=>x.tipo==='ficha'&&String(x.referencia)===String(alunoId)&&x.id!==excetoId)
  .sort((a,b)=>b.id-a.id);
 if(!fichas.length)return null;
 const secao=el('div','');
 secao.className='ficha-historico nao-imprimir';
 secao.append(el('h3','Fichas anteriores ('+fichas.length+')'));
 const lista=document.createElement('ul');
 for(const ficha of fichas){
  const item=document.createElement('li');
  const texto=el('span',ficha.nome);
  const detalhe=el('span',textoVigencia(ficha)+' · '+(ficha.campos?.objetivo||'sem objetivo')+' · '+exerciciosDaFicha(ficha).length+' exercício(s)');
  detalhe.className='celula-secundaria';
  texto.append(detalhe);
  item.append(texto,seloFicha(ficha),botao('Ver',()=>verFicha(ficha),'botao-secundario'));
  lista.append(item);
 }
 secao.append(lista);
 return secao;
}
