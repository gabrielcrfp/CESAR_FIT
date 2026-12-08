# language: pt
Funcionalidade: Conta de acesso
  Como aluno ou professor
  Quero entrar no sistema com minha própria senha
  Para que só eu veja e use minha área

  Contexto:
    Dado o aluno "Bia Souza" com CPF "529.982.247-25" nascido em "2001-03-15"
    E o professor "Carla Mendes" com CREF "123456-G/PE" e telefone "(81) 98888-1234"

  Cenário: Quem ainda não tem senha é levado ao primeiro acesso
    Quando entro com "529.982.247-25" e a senha ""
    Então devo fazer o primeiro acesso confirmando "nascimento"

  Cenário: Aluno cria a senha confirmando a data de nascimento
    Quando faço o primeiro acesso de "52998224725" confirmando "2001-03-15" com a senha "treino1" repetida "treino1"
    Então entro como "ALUNO" "Bia Souza"
    E consigo entrar com "529.982.247-25" e a senha "treino1"

  Cenário: Data de nascimento diferente do cadastro é recusada
    Quando faço o primeiro acesso de "52998224725" confirmando "2001-03-16" com a senha "treino1" repetida "treino1"
    Então vejo o erro de acesso contendo "nascimento não confere"

  Cenário: Professor confirma o telefone do cadastro
    Quando faço o primeiro acesso de "123456-G/PE" confirmando "81988881234" com a senha "aulas12" repetida "aulas12"
    Então entro como "PROFESSOR" "Carla Mendes"

  Cenário: Senha fraca é recusada
    Quando faço o primeiro acesso de "52998224725" confirmando "2001-03-15" com a senha "abcdefg" repetida "abcdefg"
    Então vejo o erro de acesso contendo "pelo menos uma letra e um número"

  Cenário: Senha errada não entra
    Dado que "52998224725" já criou a senha "treino1" confirmando "2001-03-15"
    Quando entro com "52998224725" e a senha "errada1"
    Então vejo o erro de acesso contendo "CPF ou senha incorretos"

  Cenário: Trocar a senha exige a senha atual
    Dado que "52998224725" já criou a senha "treino1" confirmando "2001-03-15"
    Quando "Bia Souza" troca a senha "errada1" por "novas22"
    Então vejo o erro de acesso contendo "Senha atual incorreta"

  Cenário: Depois de trocar, só a senha nova funciona
    Dado que "52998224725" já criou a senha "treino1" confirmando "2001-03-15"
    Quando "Bia Souza" troca a senha "treino1" por "novas22"
    Então consigo entrar com "52998224725" e a senha "novas22"
    E não consigo entrar com "52998224725" e a senha "treino1"

  Cenário: Esqueci a senha: o pedido vai para a gestão e a senha atual continua valendo
    Dado que "52998224725" já criou a senha "treino1" confirmando "2001-03-15"
    Quando "52998224725" pede uma nova senha
    Então a gestão vê 1 pedido de nova senha de "Bia Souza"
    E consigo entrar com "52998224725" e a senha "treino1"

  Cenário: Pedir de novo não cria outro pedido
    Dado que "52998224725" já criou a senha "treino1" confirmando "2001-03-15"
    E que "52998224725" pediu uma nova senha
    Quando "52998224725" pede uma nova senha
    Então a gestão vê 1 pedido de nova senha de "Bia Souza"

  Cenário: Gestão libera o pedido e a pessoa cria a senha nova no primeiro acesso
    Dado que "52998224725" já criou a senha "treino1" confirmando "2001-03-15"
    E que "52998224725" pediu uma nova senha
    Quando a gestão libera o pedido de "Bia Souza"
    E entro com "52998224725" e a senha "treino1"
    Então devo fazer o primeiro acesso confirmando "nascimento"
    E a gestão não tem pedidos de nova senha

  Cenário: Gestão recusa o pedido e a senha atual continua valendo
    Dado que "52998224725" já criou a senha "treino1" confirmando "2001-03-15"
    E que "52998224725" pediu uma nova senha
    Quando a gestão recusa o pedido de "Bia Souza"
    Então consigo entrar com "52998224725" e a senha "treino1"
    E a gestão não tem pedidos de nova senha

  Cenário: Pedido já respondido não é respondido de novo
    Dado que "52998224725" já criou a senha "treino1" confirmando "2001-03-15"
    E que "52998224725" pediu uma nova senha
    E a gestão recusa o pedido de "Bia Souza"
    Quando a gestão libera de novo o último pedido
    Então vejo o erro de acesso contendo "já foi respondido"

  Cenário: Quem nunca criou senha é orientado ao primeiro acesso
    Quando "52998224725" pede uma nova senha
    Então vejo o erro de acesso contendo "primeiro acesso"

  Cenário: Gestão redefine o acesso de quem esqueceu a senha
    Dado que "52998224725" já criou a senha "treino1" confirmando "2001-03-15"
    Quando a gestão redefine o acesso de "Bia Souza"
    E entro com "52998224725" e a senha "treino1"
    Então devo fazer o primeiro acesso confirmando "nascimento"

  Cenário: Redefinir pelo cadastro também atende o pedido pendente
    Dado que "52998224725" já criou a senha "treino1" confirmando "2001-03-15"
    E que "52998224725" pediu uma nova senha
    Quando a gestão redefine o acesso de "Bia Souza"
    Então a gestão não tem pedidos de nova senha

  Cenário: Professor inativo não entra
    Dado que "123456-G/PE" já criou a senha "aulas12" confirmando "81988881234"
    E o professor "Carla Mendes" fica inativo
    Quando entro com "123456-G/PE" e a senha "aulas12"
    Então vejo o erro de acesso contendo "inativo"
