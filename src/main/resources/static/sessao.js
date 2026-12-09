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
  // (Os pedidos de treino dos alunos ficam dentro da aba Fichas.)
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
  botao.style.cssText='padding:8px 12px;background:#dc2626;color:#fff;font-weight:700';
  botao.onmouseenter=()=>{botao.style.background='#b91c1c'};
  botao.onmouseleave=()=>{botao.style.background='#dc2626'};
  botao.onclick=sair;
  caixa.append(quem);
  if(sessao.perfil!=='GESTAO'){
   const senha=document.createElement('button');
   senha.type='button';
   senha.textContent='Trocar senha';
   senha.style.cssText='padding:8px 12px;background:transparent;color:#d4d4d8;border:1px solid #3f3f46';
   senha.style.transition='background-color .15s,border-color .15s,color .15s';
   senha.onmouseenter=()=>{senha.style.background='#27272a';senha.style.borderColor='#ff6600';senha.style.color='#fff'};
   senha.onmouseleave=()=>{senha.style.background='transparent';senha.style.borderColor='#3f3f46';senha.style.color='#d4d4d8'};
   senha.onclick=()=>abrirTrocaDeSenha(sessao);
   caixa.append(senha);
  }else{
   // Gestão: pedidos de "esqueci minha senha" aguardando resposta, com contador.
   const pedidos=document.createElement('button');
   pedidos.type='button';
   pedidos.id='pedidosSenha';
   pedidos.style.cssText='padding:8px 12px;background:transparent;color:#d4d4d8;border:1px solid #3f3f46;font-weight:600;display:flex;gap:8px;align-items:center;justify-content:center;transition:background-color .15s,border-color .15s,color .15s';
   pedidos.onmouseenter=()=>{pedidos.style.background='#27272a';pedidos.style.borderColor='#ff6600';pedidos.style.color='#fff'};
   pedidos.onmouseleave=()=>{pedidos.style.background='transparent';pedidos.style.borderColor='#3f3f46';pedidos.style.color='#d4d4d8'};
   pedidos.onclick=abrirPedidosDeSenha;
   caixa.append(pedidos);
   estiloDaConta();
   desenharBotaoPedidos(pedidos,0);
   atualizarPedidosDeSenha(pedidos);
   setInterval(()=>atualizarPedidosDeSenha(pedidos),60000);
  }
  caixa.append(botao);
  header.append(caixa);
  if(matchMedia('(max-width:760px)').matches)caixa.style.position='static';
 }

 /* ---------- Conta de acesso ---------- */

 function estiloDaConta(){
  if(document.getElementById('estiloConta'))return;
  const estilo=document.createElement('style');
  estilo.id='estiloConta';
  estilo.textContent=`
#dialogoSenha{border:0;border-radius:16px;padding:0;width:min(420px,calc(100vw - 32px));box-shadow:0 24px 60px #0006}
#dialogoSenha::backdrop{background:#0008}
#dialogoSenha form{display:grid;gap:14px;padding:24px;border-top:4px solid #ff6600}
#dialogoSenha h2{margin:0;font-size:20px}
#dialogoSenha label{display:grid;gap:6px;font-size:13px;font-weight:650;color:#3f3f46}
#dialogoSenha input{padding:11px 12px;border:1px solid #d4d4d8;border-radius:8px;font:inherit}
#dialogoSenha .dica-senha{margin:0;color:#71717a;font-size:12px}
#dialogoSenha .msg-senha{margin:0;font-weight:600;font-size:14px}
#dialogoSenha .msg-senha:empty{display:none}
#dialogoSenha .acoes-senha{display:flex;gap:8px;justify-content:flex-end}
#dialogoSenha button{padding:10px 16px;border:0;border-radius:8px;font:inherit;font-weight:700;cursor:pointer;background:#c94b00;color:#fff}
#dialogoSenha button.secundario{background:#e4e4e7;color:#18181b}
.contador-senha{min-width:20px;height:20px;padding:0 6px;border-radius:99px;background:#dc2626;color:#fff;font-size:11px;font-weight:800;display:inline-grid;place-items:center;animation:contador-senha .35s cubic-bezier(.3,1.6,.5,1)}
@keyframes contador-senha{from{transform:scale(0)}to{transform:none}}
#dialogoPedidosSenha{border:0;border-radius:16px;padding:0;width:min(520px,calc(100vw - 32px));box-shadow:0 24px 60px #0006}
#dialogoPedidosSenha[open]{animation:senha-entra .28s cubic-bezier(.2,.9,.3,1.2)}
#dialogoPedidosSenha::backdrop{background:#0008}
#dialogoPedidosSenha .conteudo{display:grid;gap:14px;padding:24px;border-top:4px solid #ff6600}
#dialogoPedidosSenha h2{margin:0;font-size:20px}
#dialogoPedidosSenha p{margin:0;color:#52525b;font-size:14px}
#dialogoPedidosSenha ul{list-style:none;margin:0;padding:0;display:grid;gap:8px;max-height:50vh;overflow:auto}
#dialogoPedidosSenha li{display:flex;gap:10px;align-items:center;justify-content:space-between;flex-wrap:wrap;padding:10px 12px;border:1px solid #e4e4e7;border-radius:10px}
#dialogoPedidosSenha li strong{display:block}
#dialogoPedidosSenha li small{color:#71717a}
#dialogoPedidosSenha .acoes{display:flex;gap:6px}
#dialogoPedidosSenha button{padding:8px 14px;border:0;border-radius:8px;font:inherit;font-weight:700;cursor:pointer;background:#c94b00;color:#fff;transition:background-color .15s}
#dialogoPedidosSenha button:hover:not(:disabled){background:#a83d00}
#dialogoPedidosSenha button.secundario{background:#e4e4e7;color:#18181b}
#dialogoPedidosSenha button.secundario:hover:not(:disabled){background:#d4d4d8}
#dialogoPedidosSenha button:disabled{opacity:.6;cursor:default}
#dialogoPedidosSenha .fechar{justify-self:end}
#dialogoPedidosSenha .filtros{display:grid;grid-template-columns:minmax(0,1fr) 150px;gap:8px}
#dialogoPedidosSenha .tipo{width:100%;margin:0;box-sizing:border-box;padding:10px 12px;border:1px solid #d4d4d8;border-radius:8px;font:inherit;background:#fff}
#dialogoPedidosSenha .tipo:focus{outline:2px solid #ff6600;outline-offset:1px;border-color:#ff6600}
#dialogoPedidosSenha .busca{width:100%;min-width:0;margin:0;box-sizing:border-box;padding:10px 12px;border:1px solid #d4d4d8;border-radius:8px;font:inherit}
#dialogoPedidosSenha .busca:focus{outline:2px solid #ff6600;outline-offset:1px;border-color:#ff6600}
#dialogoPedidosSenha li.vazio{justify-content:center;color:#71717a;border-style:dashed}
#dialogoSenha button{transition:background-color .15s,transform .1s}
#dialogoSenha button:hover:not(:disabled){background:#a83d00}
#dialogoSenha button.secundario:hover{background:#d4d4d8}
#dialogoSenha button:active{transform:scale(.97)}
#dialogoSenha button:disabled{opacity:.6;cursor:default}
#dialogoSenha input{transition:border-color .15s,box-shadow .15s}
#dialogoSenha input:focus{outline:none;border-color:#ff6600;box-shadow:0 0 0 3px #ff660026}
#dialogoSenha[open]{animation:senha-entra .28s cubic-bezier(.2,.9,.3,1.2)}
#dialogoSenha[open]::backdrop{animation:senha-fundo .25s ease-out}
#dialogoSenha.fechando{animation:senha-sai .18s ease-in forwards}
#dialogoSenha.fechando::backdrop{animation:senha-fundo .18s ease-in reverse forwards}
#dialogoSenha.erro form{animation:senha-treme .4s}
@keyframes senha-entra{from{opacity:0;transform:translateY(16px) scale(.95)}to{opacity:1;transform:none}}
@keyframes senha-sai{to{opacity:0;transform:translateY(10px) scale(.97)}}
@keyframes senha-fundo{from{background:#0000}to{background:#0008}}
@keyframes senha-treme{0%,100%{transform:none}20%,60%{transform:translateX(-6px)}40%,80%{transform:translateX(6px)}}
@media (prefers-reduced-motion:reduce){#dialogoSenha[open],#dialogoSenha[open]::backdrop,#dialogoSenha.fechando,#dialogoSenha.fechando::backdrop,#dialogoSenha.erro form{animation:none}}
.acesso-pessoa{display:flex;gap:10px;align-items:center;flex-wrap:wrap;margin-top:12px;padding:10px 12px;border-radius:10px;background:#f4f4f5;font-size:13px}
.acesso-pessoa strong{color:#3f3f46}`;
  document.head.append(estilo);
 }

 async function enviarJson(url,metodo,corpo){
  const resposta=await fetch(url,{method:metodo,headers:{'Content-Type':'application/json'},body:corpo?JSON.stringify(corpo):undefined});
  const json=await resposta.json().catch(()=>null);
  if(!resposta.ok)throw Error(json?.erro||'Não foi possível concluir. Tente novamente.');
  return json;
 }

 /** Aluno e professor trocam a própria senha (pede a atual). */
 function abrirTrocaDeSenha(sessao){
  estiloDaConta();
  document.getElementById('dialogoSenha')?.remove();
  const dialogo=document.createElement('dialog');
  dialogo.id='dialogoSenha';
  dialogo.innerHTML=`<form method="dialog">
   <h2>Trocar senha</h2>
   <label>Senha atual<input type="password" name="atual" required autocomplete="current-password"></label>
   <label>Nova senha<input type="password" name="nova" required minlength="6" maxlength="64" autocomplete="new-password"></label>
   <label>Repita a nova senha<input type="password" name="repeticao" required autocomplete="new-password"></label>
   <p class="dica-senha">De 6 a 64 caracteres, com pelo menos uma letra e um número.</p>
   <p class="msg-senha" role="status"></p>
   <div class="acoes-senha"><button type="button" class="secundario">Cancelar</button><button type="submit">Salvar senha</button></div>
  </form>`;
  document.body.append(dialogo);
  const form=dialogo.querySelector('form');
  const msg=dialogo.querySelector('.msg-senha');
  // Fecha com animação de saída; Esc também passa por aqui.
  const fechar=depois=>{
   if(dialogo.classList.contains('fechando'))return;
   if(matchMedia('(prefers-reduced-motion:reduce)').matches){dialogo.close();depois?.();return}
   dialogo.classList.add('fechando');
   setTimeout(()=>{dialogo.classList.remove('fechando');dialogo.close();depois?.()},180);
  };
  dialogo.addEventListener('cancel',evento=>{evento.preventDefault();fechar()});
  dialogo.addEventListener('click',evento=>{if(evento.target===dialogo)fechar()});
  dialogo.querySelector('.secundario').onclick=()=>fechar();
  form.onsubmit=async evento=>{
   evento.preventDefault();
   const dados=Object.fromEntries(new FormData(form));
   const salvar=form.querySelector('[type=submit]');
   salvar.disabled=true;
   msg.style.color='#3f3f46';
   msg.textContent='Salvando…';
   try{
    await enviarJson('/api/conta/senha','PUT',{perfil:sessao.perfil,id:sessao.id,...dados});
    msg.textContent='';
    form.reset();
    fechar(()=>avisar('Senha alterada','Use a nova senha no próximo login.'));
   }catch(erro){
    msg.style.color='#b00020';
    msg.textContent=erro.message;
    dialogo.classList.remove('erro');void dialogo.offsetWidth;dialogo.classList.add('erro');
   }finally{salvar.disabled=false}
  };
  dialogo.showModal();
 }

 /* ---------- Pedidos de "esqueci minha senha" (gestão) ---------- */

 async function buscarPedidosDeSenha(){
  const resposta=await fetch('/api/conta/pedidos-redefinicao');
  if(!resposta.ok)throw Error('Não foi possível carregar os pedidos de senha.');
  return resposta.json();
 }

 async function atualizarPedidosDeSenha(botaoDado){
  const botao=botaoDado||document.getElementById('pedidosSenha');
  if(!botao)return;
  let pendentes=[];
  try{pendentes=await buscarPedidosDeSenha()}catch{}
  desenharBotaoPedidos(botao,pendentes.length);
 }

 /** Ícone de chave + texto + contador vermelho quando há pedidos aguardando. */
 function desenharBotaoPedidos(botao,quantos){
  const icone=document.createElementNS('http://www.w3.org/2000/svg','svg');
  icone.setAttribute('viewBox','0 0 24 24');
  icone.setAttribute('width','16');icone.setAttribute('height','16');
  icone.setAttribute('aria-hidden','true');
  icone.innerHTML='<circle cx="8" cy="15" r="4" fill="none" stroke="currentColor" stroke-width="2"/><path d="M11 12l9-9M17 6l3 3M14 9l2 2" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>';
  const texto=document.createElement('span');
  texto.textContent='Pedidos de senha';
  botao.replaceChildren(icone,texto);
  botao.title=quantos?quantos+' pedido(s) de nova senha aguardando':'Nenhum pedido de nova senha';
  botao.setAttribute('aria-label',quantos?'Pedidos de senha, '+quantos+' aguardando':'Pedidos de senha');
  if(quantos){
   const contador=document.createElement('span');
   contador.className='contador-senha';
   contador.textContent=quantos;
   botao.append(contador);
  }
 }

 /** Lista os pedidos pendentes; a gestão confere a identidade da pessoa e libera ou recusa. */
 async function abrirPedidosDeSenha(){
  estiloDaConta();
  document.getElementById('dialogoPedidosSenha')?.remove();
  const dialogo=document.createElement('dialog');
  dialogo.id='dialogoPedidosSenha';
  const conteudo=document.createElement('div');
  conteudo.className='conteudo';
  const titulo=document.createElement('h2');
  titulo.textContent='Pedidos de nova senha';
  const dica=document.createElement('p');
  dica.textContent='Confira a identidade da pessoa antes de liberar. Liberar apaga a senha atual, e a pessoa cria uma nova no primeiro acesso.';
  const busca=document.createElement('input');
  busca.type='search';
  busca.className='busca';
  busca.placeholder='Buscar pelo nome';
  busca.setAttribute('aria-label','Buscar pedido pelo nome');
  const tipo=document.createElement('select');
  tipo.className='tipo';
  tipo.setAttribute('aria-label','Filtrar por tipo de conta');
  [['','Todos'],['ALUNO',ROTULOS.ALUNO],['PROFESSOR',ROTULOS.PROFESSOR]].forEach(([valor,rotulo])=>tipo.add(new Option(rotulo,valor)));
  const filtros=document.createElement('div');
  filtros.className='filtros';
  filtros.append(busca,tipo);
  const lista=document.createElement('ul');
  const fechar=document.createElement('button');
  fechar.type='button';
  fechar.className='secundario fechar';
  fechar.textContent='Fechar';
  fechar.onclick=()=>dialogo.close();
  conteudo.append(titulo,dica,filtros,lista,fechar);
  dialogo.append(conteudo);
  dialogo.addEventListener('close',()=>dialogo.remove());
  document.body.append(dialogo);
  dialogo.showModal();

  const responder=async(pedido,acao,botoes)=>{
   const liberar=acao==='liberacao';
   if(!await confirmar(liberar
    ?{titulo:'Liberar nova senha para '+pedido.nome+'?',texto:'A senha atual deixa de valer. No próximo login, a pessoa confirma o dado do cadastro e cria uma nova.',botao:'Liberar'}
    :{titulo:'Recusar o pedido de '+pedido.nome+'?',texto:'A senha atual continua valendo.',botao:'Recusar',perigo:true}))return;
   botoes.forEach(b=>{b.disabled=true});
   try{
    const json=await enviarJson('/api/conta/pedidos-redefinicao/'+pedido.id+'/'+acao,'POST');
    avisar(liberar?'Redefinição liberada':'Pedido recusado',json.mensagem);
    await desenhar();
    atualizarPedidosDeSenha();
   }catch(erro){
    avisar('Não deu certo',erro.message,{tipo:'erro'});
    botoes.forEach(b=>{b.disabled=false});
   }
  };
  // Busca por nome (ignora maiúsculas e acentos) e filtro por tipo de conta.
  const semAcento=t=>String(t||'').normalize('NFD').replace(/[̀-ͯ]/g,'').toLowerCase();
  let pendentes=[];
  const aviso=texto=>{const li=document.createElement('li');li.className='vazio';li.textContent=texto;lista.replaceChildren(li)};
  const desenhar=async()=>{
   try{pendentes=await buscarPedidosDeSenha()}
   catch(erro){aviso(erro.message);return}
   filtrar();
  };
  busca.addEventListener('input',()=>filtrar());
  tipo.addEventListener('change',()=>filtrar());
  const filtrar=()=>{
   if(!pendentes.length){aviso('Nenhum pedido aguardando.');return}
   const termo=semAcento(busca.value.trim());
   const achados=pendentes.filter(p=>(!termo||semAcento(p.nome).includes(termo))&&(!tipo.value||p.perfil===tipo.value));
   if(!achados.length){aviso('Nenhum pedido encontrado com esse filtro.');return}
   lista.replaceChildren(...achados.map(pedido=>{
    const li=document.createElement('li');
    const quem=document.createElement('span');
    const nome=document.createElement('strong');
    nome.textContent=pedido.nome;
    const detalhe=document.createElement('small');
    detalhe.textContent=ROTULOS[pedido.perfil]+' · pediu em '+dataHoraBR(pedido.pedidoEm)+' às '+String(pedido.pedidoEm).slice(11,16);
    quem.append(nome,detalhe);
    const acoes=document.createElement('span');
    acoes.className='acoes';
    const liberar=document.createElement('button');
    liberar.type='button';
    liberar.textContent='Liberar';
    const recusar=document.createElement('button');
    recusar.type='button';
    recusar.className='secundario';
    recusar.textContent='Recusar';
    liberar.onclick=()=>responder(pedido,'liberacao',[liberar,recusar]);
    recusar.onclick=()=>responder(pedido,'recusa',[liberar,recusar]);
    acoes.append(liberar,recusar);
    li.append(quem,acoes);
    return li;
   }));
  };
  await desenhar();
 }

 function dataHoraBR(iso){
  if(!iso)return '—';
  const [data]=String(iso).split('T');
  const [a,m,d]=data.split('-');
  return d+'/'+m+'/'+a;
 }

 /** Bloco "Acesso ao sistema" no Ver do aluno e do instrutor; a gestão pode redefinir o acesso. */
 function blocoAcesso(perfil,id){
  estiloDaConta();
  const bloco=document.createElement('div');
  bloco.className='acesso-pessoa';
  const texto=document.createElement('span');
  texto.textContent='Acesso ao sistema: carregando…';
  bloco.append(texto);
  async function carregar(){
   try{
    const s=await enviarJson('/api/conta/'+perfil+'/'+id,'GET');
    texto.replaceChildren();
    const rotulo=document.createElement('strong');
    rotulo.textContent='Acesso ao sistema: ';
    texto.append(rotulo,s.temSenha
     ?'senha criada em '+dataHoraBR(s.criadaEm)+(s.senhaAlteradaEm&&s.senhaAlteradaEm!==s.criadaEm?' · alterada em '+dataHoraBR(s.senhaAlteradaEm):'')
     :'ainda não fez o primeiro acesso');
    bloco.querySelector('button')?.remove();
    if(s.temSenha&&atual()?.perfil==='GESTAO'){
     const redefinir=document.createElement('button');
     redefinir.type='button';
     redefinir.className='botao-pequeno botao-perigo';
     redefinir.textContent='Redefinir acesso';
     redefinir.onclick=async()=>{
      const ok=await confirmar({titulo:'Redefinir o acesso?',texto:'A senha atual deixa de valer. No próximo login, a pessoa cria uma nova confirmando um dado do cadastro.',botao:'Redefinir',perigo:true});
      if(!ok)return;
      redefinir.disabled=true;
      try{await enviarJson('/api/conta/'+perfil+'/'+id,'DELETE');await carregar();avisar('Acesso redefinido','No próximo login, a pessoa entra deixando a senha em branco e cria uma nova.')}
      catch(erro){texto.textContent=erro.message;redefinir.disabled=false}
     };
     bloco.append(redefinir);
    }
   }catch(erro){texto.textContent='Acesso ao sistema: '+erro.message}
  }
  carregar();
  return bloco;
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

 /* ---------- Popups do sistema (podem ser usados por qualquer tela) ----------
  * CesarSessao.avisar('Título','Texto')                      → aviso com ✓ (ou {tipo:'erro'} com ✕)
  * await CesarSessao.confirmar({titulo,texto,botao,perigo}) → true se a pessoa confirmar
  */
 function estiloDosPopups(){
  if(document.getElementById('estiloPopupCesar'))return;
  const estilo=document.createElement('style');
  estilo.id='estiloPopupCesar';
  estilo.textContent=`
.popup-cesar{border:0;border-radius:18px;padding:30px 28px 22px;width:min(420px,92vw);text-align:center;box-shadow:0 20px 60px #0004;font:inherit;color:#18181b;animation:popup-entra .3s cubic-bezier(.3,1.4,.5,1)}
.popup-cesar::backdrop{background:#18181b80}
.popup-cesar h2{margin:14px 0 6px;font-size:21px}
.popup-cesar p{margin:0 0 20px;color:#52525b;line-height:1.45}
.popup-cesar .popup-botoes{display:flex;gap:10px;justify-content:center;flex-wrap:wrap}
.popup-cesar button{min-width:130px;padding:11px 18px;border:0;border-radius:8px;font:inherit;font-weight:700;cursor:pointer;background:#c94b00;color:#fff;margin:0}
.popup-cesar button.popup-perigo{background:#dc2626}
.popup-cesar button.popup-voltar{background:#f4f4f5;color:#3f3f46}
.popup-icone{width:68px;height:68px;margin:0 auto;border-radius:50%;display:grid;place-items:center;font-size:34px;font-weight:800;color:#fff;animation:popup-icone .5s cubic-bezier(.3,1.6,.5,1) .1s both}
.popup-icone.ok{background:#16a34a;box-shadow:0 0 0 10px #16a34a22}
.popup-icone.erro{background:#dc2626;box-shadow:0 0 0 10px #dc262622}
.popup-icone.pergunta{background:#c94b00;box-shadow:0 0 0 10px #c94b0022}
.popup-icone.perigo{background:#dc2626;box-shadow:0 0 0 10px #dc262622}
@keyframes popup-entra{from{opacity:0;transform:translateY(12px) scale(.96)}to{opacity:1;transform:none}}
@keyframes popup-icone{from{transform:scale(0) rotate(-30deg)}to{transform:none}}
@media (prefers-reduced-motion:reduce){.popup-cesar,.popup-icone{animation:none}}`;
  document.head.append(estilo);
 }
 function abrirPopup(icone,classe,titulo,texto,botoes){
  estiloDosPopups();
  const popup=document.createElement('dialog');
  popup.className='popup-cesar';
  const simbolo=document.createElement('div');
  simbolo.className='popup-icone '+classe;
  simbolo.textContent=icone;
  const h=document.createElement('h2');
  h.textContent=titulo;
  const p=document.createElement('p');
  p.textContent=texto||'';
  const area=document.createElement('div');
  area.className='popup-botoes';
  area.append(...botoes);
  popup.append(simbolo,h,p,area);
  popup.addEventListener('close',()=>popup.remove());
  document.body.append(popup);
  popup.showModal();
  botoes.at(-1).focus();
  return popup;
 }
 function botaoPopup(texto,classe=''){
  const b=document.createElement('button');
  b.type='button';
  b.textContent=texto;
  if(classe)b.className=classe;
  return b;
 }
 function avisar(titulo,texto,{tipo='ok'}={}){
  const ok=botaoPopup('OK');
  const popup=abrirPopup(tipo==='erro'?'✕':'✓',tipo==='erro'?'erro':'ok',titulo,texto,[ok]);
  popup.addEventListener('click',evento=>{if(evento.target===popup)popup.close()});
  ok.onclick=()=>popup.close();
 }
 function confirmar({titulo,texto,botao='Confirmar',voltar='Voltar',perigo=false}){
  return new Promise(resolver=>{
   const nao=botaoPopup(voltar,'popup-voltar');
   const sim=botaoPopup(botao,perigo?'popup-perigo':'');
   const popup=abrirPopup(perigo?'!':'?',perigo?'perigo':'pergunta',titulo,texto,[nao,sim]);
   let resposta=false;
   nao.onclick=()=>popup.close();
   sim.onclick=()=>{resposta=true;popup.close()};
   popup.addEventListener('close',()=>resolver(resposta));
  });
 }

 return {atual,salvar,sair,inicio,permitido,rota,exigir,ajustarModulos,montarNav,blocoAcesso,ROTULOS,avisar,confirmar};
})();
