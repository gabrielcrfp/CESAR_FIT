// Sessão do usuário: guarda no navegador quem entrou (aluno, professor ou gestão) e decide
// quais telas cada perfil vê. Protótipo: o controle é feito nas telas; a API ainda não exige login.
const CesarSessao=(()=>{
 const CHAVE='cesarfit.sessao';
 const ROTULOS={ALUNO:'Aluno',PROFESSOR:'Professor',GESTAO:'Gestão'};
 // Módulos (itens do menu lateral) liberados para cada perfil.
 const MODULOS={
  GESTAO:['Planos','Alunos','Financeiro','Aulas','Treinos','Manutenção','Avaliações'],
  PROFESSOR:['Treinos','Avaliações'],
  ALUNO:['Minha área']
 };
 // Abas internas que um perfil não vê (o professor não cadastra instrutores).
 const ABAS_OCULTAS={PROFESSOR:{Treinos:['instrutor']}};
 const ROTAS={'Financeiro':'/financeiro.html','Manutenção':'/manutencao.html','Avaliações':'/avaliacoes.html','Minha área':'/aluno.html'};
 const INICIO={GESTAO:'/',PROFESSOR:'/#Treinos',ALUNO:'/aluno.html'};

 function atual(){
  try{return JSON.parse(sessionStorage.getItem(CHAVE))}catch{return null}
 }
 function salvar(sessao){sessionStorage.setItem(CHAVE,JSON.stringify(sessao))}
 function sair(){sessionStorage.removeItem(CHAVE);location.href='/login.html'}
 function inicio(sessao=atual()){return sessao?INICIO[sessao.perfil]:'/login.html'}
 function permitido(modulo,sessao=atual()){return !!sessao&&MODULOS[sessao.perfil].includes(modulo)}
 function rota(modulo){return ROTAS[modulo]||'/#'+encodeURIComponent(modulo)}

 /** Exige uma sessão de um dos perfis informados; senão volta ao login ou à tela inicial do perfil. */
 function exigir(perfis){
  const sessao=atual();
  if(!sessao||!MODULOS[sessao.perfil]){location.replace('/login.html');throw Error('Sessão necessária')}
  if(!perfis.includes(sessao.perfil)){location.replace(inicio(sessao));throw Error('Perfil sem acesso a esta tela')}
  quandoPronto(()=>mostrarUsuario(sessao));
  return sessao;
 }

 /** Tira do mapa de módulos da tela principal o que o perfil não vê. */
 function ajustarModulos(modulos,sessao=atual()){
  for(const nome of Object.keys(modulos))if(!permitido(nome,sessao))delete modulos[nome];
  for(const [nome,abas] of Object.entries(ABAS_OCULTAS[sessao?.perfil]||{})){
   if(modulos[nome])modulos[nome]=modulos[nome].filter(aba=>!abas.includes(aba));
  }
  // O professor começa pela lista dos próprios alunos.
  if(sessao?.perfil==='PROFESSOR'&&modulos.Treinos)modulos.Treinos=['meusAlunos',...modulos.Treinos];
  return modulos;
 }

 /** Monta o menu lateral das telas próprias (Financeiro, Manutenção, Avaliações, Minha área). */
 function montarNav(ativo){
  const nav=document.getElementById('nav');
  for(const modulo of MODULOS[atual().perfil]){
   const b=document.createElement('button');
   b.textContent=modulo;
   if(modulo===ativo)b.setAttribute('aria-current','page');
   else b.onclick=()=>{location.href=rota(modulo)};
   nav.append(b);
  }
 }

 function mostrarUsuario(sessao){
  const header=document.querySelector('header');
  if(!header||document.getElementById('sessaoUsuario'))return;
  const caixa=document.createElement('div');
  caixa.id='sessaoUsuario';
  caixa.style.cssText='position:absolute;left:24px;right:24px;bottom:24px;display:grid;gap:8px;color:#d4d4d8;font-size:13px';
  const quem=document.createElement('span');
  quem.textContent=sessao.nome+' · '+ROTULOS[sessao.perfil];
  const botao=document.createElement('button');
  botao.type='button';
  botao.textContent='Sair';
  botao.style.cssText='padding:8px 12px;background:#2a2a2a;color:#fff';
  botao.onclick=sair;
  caixa.append(quem,botao);
  header.append(caixa);
  if(matchMedia('(max-width:760px)').matches)caixa.style.position='static';
 }

 function quandoPronto(fn){
  if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',fn);else fn();
 }

 // Animação de entrada (a mesma da tela principal): os blocos surgem ao abrir a página
 // e ao trocar de aba. A tela principal (index.html) já tem a sua própria.
 function prepararAnimacoes(){
  if(document.getElementById('painelPrincipal'))return;
  const estilo=document.createElement('style');
  estilo.textContent='@keyframes entrar{from{opacity:0;transform:translateY(8px)}to{opacity:1;transform:none}}'
   +'.entrando{animation:entrar .3s ease-out both}'
   +'@media (prefers-reduced-motion:reduce){.entrando{animation:none}}';
  document.head.append(estilo);
  // Blocos = seções e barras de abas visíveis do main, inclusive dentro dos painéis (sem contar o que está dentro de outra seção).
  const blocos=()=>[...document.querySelectorAll('main section, main .abas, main [role=tablist]')]
   .filter(b=>!b.parentElement.closest('section')&&b.offsetParent!==null);
  const reanimar=(lista)=>lista.forEach((bloco,i)=>{
   bloco.classList.remove('entrando');
   void bloco.offsetWidth;
   bloco.style.animationDelay=Math.min(i,5)*0.05+'s';
   bloco.classList.add('entrando');
  });
  const inicial=blocos();
  reanimar(inicial.length?inicial:[...document.querySelectorAll('main')]);
  // Troca de aba: botões com aria-pressed; anima os blocos que vêm depois das abas (o conteúdo da aba).
  document.addEventListener('click',evento=>{
   const botao=evento.target.closest('button[aria-pressed]');
   if(!botao)return;
   setTimeout(()=>reanimar(blocos().filter(b=>!b.contains(botao)
    &&(botao.compareDocumentPosition(b)&Node.DOCUMENT_POSITION_FOLLOWING))));
  });
 }
 quandoPronto(prepararAnimacoes);

 return {atual,salvar,sair,inicio,permitido,rota,exigir,ajustarModulos,montarNav,ROTULOS};
})();
