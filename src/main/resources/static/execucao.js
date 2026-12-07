// Animação de execução dos exercícios (Ver do exercício, ficha na gestão e Minha área do aluno).
// As animações do catálogo inicial são © Gym visual e precisam exibir o crédito.
const CesarExecucao=(()=>{
 const CREDITO='© Gym visual — gymvisual.com';
 const estilo=document.createElement('style');
 estilo.textContent=`
.execucao{display:flex;gap:16px;align-items:flex-start;flex-wrap:wrap;margin:4px 0 12px}
.execucao img{width:180px;height:180px;border-radius:12px;background:#fff;border:1px solid #e4e4e7;object-fit:contain}
.execucao div{flex:1;min-width:180px}
.execucao p{margin:0 0 8px}
.execucao small{color:#71717a}
.botao-execucao{margin-left:8px;padding:2px 10px;font-size:12px;border-radius:99px;background:#fff4eb;color:#983900;border:1px solid #ffd2b0;cursor:pointer}
.botao-execucao:hover{background:#ffe6d1}
.linha-execucao td{background:#fafafa}`;
 document.head.append(estilo);

 function tem(exercicio){return Boolean(exercicio?.campos?.demonstracao)}

 function figura(exercicio,{comDetalhe=true}={}){
  const caixa=document.createElement('div');
  caixa.className='execucao';
  const img=document.createElement('img');
  img.src=exercicio.campos.demonstracao;
  img.alt='Execução: '+exercicio.nome;
  img.loading='lazy';
  img.width=img.height=180;
  const texto=document.createElement('div');
  if(comDetalhe&&exercicio.detalhe){const p=document.createElement('p');p.textContent=exercicio.detalhe;texto.append(p)}
  if(exercicio.campos.demonstracao.startsWith('/exercicios/')){
   const credito=document.createElement('small');credito.textContent='Animação: '+CREDITO;texto.append(credito);
  }
  caixa.append(img,texto);
  return caixa;
 }

 /** Botão que abre/fecha, logo abaixo da linha da tabela, a animação do exercício. */
 function botao(exercicio){
  const b=document.createElement('button');
  b.type='button';
  b.className='botao-execucao';
  b.textContent='▶ Como fazer';
  b.setAttribute('aria-expanded','false');
  b.onclick=()=>{
   const tr=b.closest('tr');
   const aberta=tr.nextElementSibling?.classList.contains('linha-execucao');
   if(aberta)tr.nextElementSibling.remove();
   else{
    const linha=document.createElement('tr');
    linha.className='linha-execucao';
    const td=document.createElement('td');
    td.colSpan=tr.children.length;
    td.append(figura(exercicio));
    linha.append(td);
    tr.after(linha);
   }
   b.textContent=aberta?'▶ Como fazer':'▼ Ocultar';
   b.setAttribute('aria-expanded',String(!aberta));
  };
  return b;
 }

 return {tem,figura,botao};
})();
