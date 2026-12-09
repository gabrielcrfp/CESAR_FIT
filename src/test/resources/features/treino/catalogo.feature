# language: pt
Funcionalidade: Cadastro de exercícios e de instrutores
  Como gestor da academia
  Quero manter o catálogo de exercícios, com a demonstração da execução, e os instrutores
  Para que as fichas sejam montadas com dados válidos

  Contexto:
    Dado o aluno ativo "João"
    E o instrutor "Carla" com CREF "123456-G/PE"
    E o exercício "Supino reto" do grupo "Peitoral"

  Cenário: Nome de exercício não pode se repetir
    Quando cadastro o exercício " supino RETO " do grupo "Peitoral"
    Então vejo o erro contendo "Já existe um exercício com esse nome"

  Cenário: Exercício usado em ficha não pode ser excluído
    Dado que "João" já tem a ficha "Treino A" com "Supino reto" no treino "A"
    Quando excluo o exercício "Supino reto"
    Então vejo o erro contendo "Exercício usado em fichas não pode ser excluído"

  Cenário: Exercício fora de fichas pode ser excluído
    Quando excluo o exercício "Supino reto"
    Então o exercício "Supino reto" não existe mais

  Cenário: Exercício com demonstração por link
    Quando cadastro o exercício "Rosca Scott" do grupo "Bíceps" com a demonstração "https://site.com/scott.gif"
    Então o exercício "Rosca Scott" tem a demonstração "https://site.com/scott.gif"

  Cenário: Link de demonstração precisa ser http ou https
    Quando cadastro o exercício "Rosca Scott" do grupo "Bíceps" com a demonstração "javascript:alert(1)"
    Então vejo o erro contendo "Demonstração inválida"

  Cenário: Demonstração enviada como arquivo
    Quando envio uma imagem GIF como demonstração do exercício "Supino reto"
    Então o exercício "Supino reto" mostra a imagem enviada

  Cenário: Arquivo que não é imagem é recusado
    Quando envio um arquivo de texto como demonstração
    Então vejo o erro contendo "Formato não aceito"

  Cenário: Demonstração pode ser removida
    Dado o exercício "Remada baixa" do grupo "Costas"
    Quando cadastro o exercício "Puxada" do grupo "Costas" com a demonstração "https://site.com/puxada.gif"
    E removo a demonstração do exercício "Puxada"
    Então o exercício "Puxada" fica sem demonstração

  Cenário: CREF não pode se repetir
    Quando cadastro o instrutor "Diego" com CREF "123456-g/pe"
    Então vejo o erro contendo "CREF já cadastrado"

  Cenário: CREF precisa seguir o formato
    Quando cadastro o instrutor "Diego" com CREF "12345"
    Então vejo o erro contendo "000000-G/UF"

  Cenário: Instrutor com fichas não pode ser excluído
    Dado que "João" já tem a ficha "Treino A" com "Supino reto" no treino "A"
    Quando excluo o instrutor "Carla"
    Então vejo o erro contendo "altere a situação para INATIVO"
