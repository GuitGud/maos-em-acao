# language: pt
Funcionalidade: Entregas e estornos rastreáveis
  Contexto:
    Dado uma campanha publicada com estoque de 10 unidades

  Esquema do Cenário: Registrar entrega e saída vinculada sem ultrapassar o saldo
    Quando a gestão registra uma entrega de <quantidade> unidades
    Então a entrega fica "ENTREGUE"
    E o estoque deve ser <saldo>
    E há uma única movimentação de <saída> unidades do tipo "ENTREGA" vinculada à mesma entrega
    E há uma única necessidade para o item com meta de 100 unidades

    Exemplos:
      | quantidade | saldo | saída |
      | 1          | 9     | -1    |
      | 10         | 0     | -10   |

  Cenário: Usar o saldo compartilhado entre campanhas
    Dado outra campanha publicada para o mesmo item
    Quando a gestão registra uma entrega de 4 unidades
    Então a entrega fica "ENTREGUE"
    E o estoque deve ser 6

  Cenário: Recusar entrega acima do saldo sem gerar histórico
    Quando a gestão registra uma entrega de 11 unidades
    Então a operação deve ser recusada com "insuficiente"
    E o estoque deve ser 10
    E não há entrega nem baixa registrada

  Esquema do Cenário: Recusar entrega sem quantidade positiva
    Quando a gestão registra uma entrega de <quantidade> unidades
    Então a operação deve ser recusada com "Quantidade deve ser positiva"
    E o estoque deve ser 10
    E não há entrega nem baixa registrada

    Exemplos:
      | quantidade |
      | 0          |
      | -1         |

  Cenário: Impedir novas entregas após encerrar a campanha
    Dado a gestão encerra a campanha
    Quando a gestão registra uma entrega de 3 unidades
    Então a operação deve ser recusada com "Campanha não está publicada"
    E não há entrega nem baixa registrada

  Cenário: Permitir entrega por voluntário aprovado inscrito na campanha
    Dado um turno futuro com 2 vagas
    E que o voluntário já se inscreveu no turno
    Quando o voluntário registra uma entrega de 3 unidades
    Então a entrega fica "ENTREGUE"
    E o estoque deve ser 7

  Cenário: Permitir entrega por voluntário que já teve a presença confirmada
    Dado um turno futuro com 2 vagas
    E que a presença do voluntário foi confirmada
    Quando o voluntário registra uma entrega de 3 unidades
    Então a entrega fica "ENTREGUE"
    E o estoque deve ser 7

  Cenário: Recusar entrega por voluntário com cadastro pendente
    Dado um voluntário com cadastro pendente
    Quando o voluntário registra uma entrega de 1 unidade
    Então a operação deve ser recusada com "não aprovado"
    E não há entrega nem baixa registrada

  Cenário: Exigir participação na própria campanha
    Dado que o voluntário participa apenas de outra campanha
    Quando o voluntário registra uma entrega de 1 unidade
    Então a operação deve ser recusada com "participar desta campanha"
    E não há entrega nem baixa registrada

  Cenário: Impedir entrega de quem cancelou a inscrição
    Dado um turno futuro com 2 vagas
    E que o voluntário já se inscreveu no turno
    E o voluntário cancela a inscrição
    Quando o voluntário registra uma entrega de 1 unidade
    Então a operação deve ser recusada com "participar desta campanha"

  Esquema do Cenário: Calcular e guardar a prioridade aplicada ao destinatário
    Quando a gestão registra entrega de 2 unidades para "FAM-002" com vulnerabilidade <vulnerabilidade>, <membros> membros e critério "<critério>"
    Então a entrega preserva o destinatário "FAM-002" e a pontuação <pontos>

    Exemplos:
      | vulnerabilidade | membros | critério         | pontos |
      | 4               | 7       | VULNERABILIDADE  | 407    |
      | 4               | 7       | TAMANHO_FAMILIA  | 704    |
      | 1               | 1       | VULNERABILIDADE  | 101    |
      | 5               | 100     | TAMANHO_FAMILIA  | 10005  |

  Esquema do Cenário: Validar limites de vulnerabilidade e tamanho da família
    Quando a gestão registra entrega de 2 unidades para "FAM-002" com vulnerabilidade <vulnerabilidade>, <membros> membros e critério "VULNERABILIDADE"
    Então a operação deve ser recusada com "Vulnerabilidade ou número de membros inválido"
    E o estoque deve ser 10
    E não há entrega nem baixa registrada

    Exemplos:
      | vulnerabilidade | membros |
      | 0               | 4       |
      | 6               | 4       |
      | 3               | 0       |
      | 3               | 101     |

  Esquema do Cenário: Exigir código de até 150 caracteres para identificar o destinatário
    Quando a gestão registra entrega de 2 unidades para <destino> com vulnerabilidade 3, 4 membros e critério "VULNERABILIDADE"
    Então a operação deve ser recusada com "máximo 150"
    E não há entrega nem baixa registrada

    Exemplos:
      | destino                    |
      | " "                        |
      | um texto de 151 caracteres |

  Cenário: Recusar critério de prioridade desconhecido
    Quando a gestão registra entrega de 2 unidades para "FAM-002" com vulnerabilidade 3, 4 membros e critério "OUTRO"
    Então a operação deve ser recusada com "Critério de prioridade inválido"
    E o estoque deve ser 10
    E não há entrega nem baixa registrada

  Cenário: Estornar toda a quantidade uma única vez e preservar o vínculo
    Dado a gestão registra uma entrega de 4 unidades
    Quando a gestão estorna a entrega com motivo "Devolução"
    Então a entrega fica "ESTORNADA"
    E o estoque deve ser 10
    E há uma única movimentação de -4 unidades do tipo "ENTREGA" vinculada à mesma entrega
    E há uma única movimentação de 4 unidades do tipo "ESTORNO" vinculada à mesma entrega
    Quando a gestão estorna a entrega com motivo "Outra devolução"
    Então a operação deve ser recusada com "já estornada"
    E há uma única movimentação de 4 unidades do tipo "ESTORNO" vinculada à mesma entrega
    E o estoque deve ser 10

  Esquema do Cenário: Exigir motivo de até 500 caracteres antes de estornar
    Dado a gestão registra uma entrega de 4 unidades
    Quando a gestão estorna a entrega com motivo <motivo>
    Então a operação deve ser recusada com "máximo 500"
    E a entrega fica "ENTREGUE"
    E o estoque deve ser 6

    Exemplos:
      | motivo                     |
      | ""                         |
      | um texto de 501 caracteres |

  Cenário: Reservar à gestão o estorno mesmo quando o voluntário registrou a entrega
    Dado um turno futuro com 2 vagas
    E que o voluntário já se inscreveu no turno
    E o voluntário registra uma entrega de 4 unidades
    Quando o voluntário estorna a entrega com motivo "Devolução"
    Então o acesso deve ser negado
    E a entrega fica "ENTREGUE"
    E o estoque deve ser 6

  Cenário: Permitir estorno mesmo depois do encerramento
    Dado a gestão registra uma entrega de 4 unidades
    E a gestão encerra a campanha
    Quando a gestão estorna a entrega com motivo "Devolução tardia"
    Então a entrega fica "ESTORNADA"
    E o estoque deve ser 10
