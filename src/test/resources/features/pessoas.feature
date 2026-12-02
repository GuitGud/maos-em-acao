# language: pt
Funcionalidade: Identidade, aprovação e acesso do voluntário

  Cenário: Cadastrar conta pública como voluntário pendente com e-mail normalizado
    Quando é solicitado cadastro com nome "Pessoa voluntária", e-mail "NOVO@Test.Local" e senha "SenhaVoluntaria123!"
    Então a API responde com 200
    E o cadastro de "novo@test.local" fica pendente com a senha "SenhaVoluntaria123!" protegida

  Cenário: Recusar e-mail já cadastrado sem distinguir maiúsculas
    Quando é solicitado cadastro com nome "Outra pessoa", e-mail "BDD-ANA@Test.Local" e senha "SenhaVoluntaria123!"
    Então a API responde com 422
    E a API informa "E-mail já cadastrado"

  Esquema do Cenário: Validar nome, formato do e-mail e comprimento da senha
    Quando é solicitado cadastro com nome <nome>, e-mail "<email>" e senha <senha>
    Então a API responde com 400

    Exemplos:
      | nome                       | email           | senha                     |
      | ""                         | novo@test.local | "SenhaVoluntaria123!"     |
      | um texto de 101 caracteres | novo@test.local | "SenhaVoluntaria123!"     |
      | "Pessoa nova"              | email-inválido  | "SenhaVoluntaria123!"     |
      | "Pessoa nova"              | novo@test.local | "Curta11"                 |
      | "Pessoa nova"              | novo@test.local | um texto de 65 caracteres |

  Esquema do Cenário: Contar a senha Unicode em bytes ao validar o cadastro
    Quando é solicitado cadastro com uma senha de <caracteres> caracteres multibyte
    Então a API responde com <status>

    Exemplos:
      | caracteres | status |
      | 36         | 200    |
      | 37         | 422    |

  Cenário: Autenticar com a senha correta e encerrar a sessão
    Dado uma conta cadastrada com e-mail "novo@test.local" e senha "SenhaVoluntaria123!"
    Quando a pessoa entra com e-mail "novo@test.local" e senha "SenhaVoluntaria123!"
    Então a API responde com 204
    E a sessão dá acesso ao painel de "novo@test.local"
    Quando a pessoa encerra a sessão
    Então a API responde com 204
    E a sessão anterior é encerrada e o painel exige acesso autenticado

  Cenário: Recusar autenticação com senha incorreta
    Dado uma conta cadastrada com e-mail "novo@test.local" e senha "SenhaVoluntaria123!"
    Quando a pessoa entra com e-mail "novo@test.local" e senha "OutraSenha123!"
    Então a API responde com 401

  Cenário: Aprovação da gestão dá acesso a turnos e avisa o voluntário
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E um voluntário com cadastro pendente
    Quando a gestão aprova o voluntário
    Então o voluntário está aprovado
    E o voluntário recebe um único aviso não lido sobre "cadastro foi aprovado"
    Quando o voluntário se inscreve no turno
    Então a inscrição fica "INSCRITO" com 0 horas

  Cenário: Impedir autoaprovação do cadastro pendente
    Dado um voluntário com cadastro pendente
    Quando o voluntário aprova o voluntário
    Então o acesso deve ser negado

  Cenário: Impedir nova aprovação de conta já aprovada
    Quando a gestão aprova o voluntário
    Então a operação deve ser recusada com "Voluntário já aprovado"

  Cenário: Alterar somente o nome do próprio perfil
    Quando o voluntário altera o próprio nome para " Ana Silva "
    Então somente o nome do voluntário passa a ser "Ana Silva"

  Esquema do Cenário: Exigir nome de até 100 caracteres ao editar o perfil
    Quando o voluntário altera o próprio nome para <nome>
    Então a operação deve ser recusada com "máximo 100"

    Exemplos:
      | nome                       |
      | ""                         |
      | um texto de 101 caracteres |

  Cenário: Restringir os registros exibidos ao voluntário
    Dado uma campanha em rascunho e registros privados de dois voluntários
    Quando o voluntário abre o painel
    Então o painel mostra apenas dados próprios e campanhas visíveis ao voluntário

  Esquema do Cenário: Reconhecer participação e dedicação pelas horas confirmadas
    Quando o sistema calcula o selo para <horas> horas confirmadas
    Então o selo é "<selo>"

    Exemplos:
      | horas | selo                                               |
      | 0     | Voluntário                                         |
      | 1     | Voluntário • Mãos presentes                         |
      | 19    | Voluntário • Mãos presentes                         |
      | 20    | Voluntário • Mãos presentes • Dedicação (20h+)       |
