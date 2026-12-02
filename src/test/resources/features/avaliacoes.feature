# language: pt
Funcionalidade: Avaliação de participação em turnos
  Contexto:
    Dado uma campanha publicada
    E um turno futuro com 1 vaga

  Cenário: Avaliar somente com presença confirmada
    Dado que o voluntário já se inscreveu no turno
    Quando o voluntário avalia a ação com nota 5 e comentário "Boa organização"
    Então a operação deve ser recusada com "exige presença confirmada"

  Cenário: Ausência não autoriza uma avaliação
    Dado que o voluntário já se inscreveu no turno
    E que o turno já terminou
    E a gestão conclui o turno
    E a gestão marca ausência
    Quando o voluntário avalia a ação com nota 5 e comentário "Boa organização"
    Então a operação deve ser recusada com "exige presença confirmada"

  Cenário: Registrar e editar uma única avaliação por inscrição
    Dado que a presença do voluntário foi confirmada
    Quando o voluntário avalia a ação com nota 1 e comentário "Ação atrasou"
    Então a inscrição tem uma única avaliação com nota 1 e comentário "Ação atrasou"
    Quando o voluntário avalia a ação com nota 5 e comentário "A organização melhorou"
    Então a inscrição tem uma única avaliação com nota 5 e comentário "A organização melhorou"

  Esquema do Cenário: Aceitar somente notas entre 1 e 5
    Dado que a presença do voluntário foi confirmada
    Quando o voluntário avalia a ação com nota <nota> e comentário "Boa organização"
    Então a operação deve ser recusada com "Nota deve estar entre 1 e 5"

    Exemplos:
      | nota |
      | 0    |
      | 6    |

  Esquema do Cenário: Exigir comentário de até 1000 caracteres na avaliação
    Dado que a presença do voluntário foi confirmada
    Quando o voluntário avalia a ação com nota 5 e comentário <comentário>
    Então a operação deve ser recusada com "máximo 1000"

    Exemplos:
      | comentário                  |
      | ""                          |
      | um texto de 1001 caracteres |

  Cenário: Impedir que outra voluntária avalie uma inscrição alheia
    Dado que a presença do voluntário foi confirmada
    Quando a outra voluntária avalia a ação com nota 5 e comentário "Minha avaliação"
    Então o acesso deve ser negado

  Cenário: Permitir à gestão registrar a avaliação de uma presença confirmada
    Dado que a presença do voluntário foi confirmada
    Quando a gestão avalia a ação com nota 4 e comentário "Registrado a pedido do participante"
    Então a inscrição tem uma única avaliação com nota 4 e comentário "Registrado a pedido do participante"
