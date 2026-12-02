# language: pt
Funcionalidade: Catálogo e histórico de estoque

  Cenário: Cadastrar um item com unidade e saldo inicial zero
    Quando a gestão cadastra o item "Feijão" na unidade "kg"
    Então o item do catálogo é "Feijão" na unidade "kg"
    E o estoque deve ser 0

  Cenário: Recusar nome de item duplicado sem distinguir maiúsculas
    Quando a gestão cadastra o item "arroz bdd" na unidade "g"
    Então a operação deve ser recusada com "Item já cadastrado"

  Esquema do Cenário: Exigir nome e unidade dentro dos limites do catálogo
    Quando a gestão cadastra o item <nome> na unidade <unidade>
    Então a operação deve ser recusada com "máximo <limite>"

    Exemplos:
      | nome                       | unidade                   | limite |
      | ""                         | "kg"                      | 100    |
      | "Feijão"                   | ""                        | 30     |
      | um texto de 101 caracteres | "kg"                      | 100    |
      | "Feijão"                   | um texto de 31 caracteres | 30     |

  Cenário: Reservar à gestão o cadastro de itens
    Quando o voluntário cadastra o item "Feijão" na unidade "kg"
    Então o acesso deve ser negado

  Cenário: Somar a doação ao saldo e registrar origem, autor e instante
    Dado uma campanha publicada
    Quando a gestão movimenta 6 unidades como "DOACAO" com motivo "Mercado do bairro"
    Então o estoque deve ser 6
    E o histórico registra 6 unidades como "DOACAO" com motivo "Mercado do bairro"

  Esquema do Cenário: Recusar doação com quantidade nula ou negativa
    Dado uma campanha publicada
    Quando a gestão movimenta <quantidade> unidades como "DOACAO" com motivo "Mercado"
    Então a operação deve ser recusada com "Doação deve ser positiva"
    E o estoque deve ser 0

    Exemplos:
      | quantidade |
      | 0          |
      | -1         |

  Cenário: Exigir campanha publicada para movimentações manuais
    Quando a gestão movimenta 3 unidades como "DOACAO" com motivo "Comunidade"
    Então a operação deve ser recusada com "Campanha não está publicada"

  Cenário: Impedir lançamento manual de uma saída de entrega
    Dado uma campanha publicada
    Quando a gestão movimenta 3 unidades como "ENTREGA" com motivo "Saída sem entrega"
    Então a operação deve ser recusada com "Tipo de movimentação inválido"

  Cenário: Reservar à gestão as movimentações manuais
    Dado uma campanha publicada
    Quando o voluntário movimenta 3 unidades como "DOACAO" com motivo "Comunidade"
    Então o acesso deve ser negado
    E o estoque deve ser 0

  Esquema do Cenário: Ajustar o saldo em qualquer direção e preservar a justificativa
    Dado uma campanha publicada com estoque de 10 unidades
    Quando a gestão movimenta <ajuste> unidades como "AJUSTE" com motivo "Contagem física"
    Então o estoque deve ser <saldo>
    E o histórico registra <ajuste> unidades como "AJUSTE" com motivo "Contagem física"

    Exemplos:
      | ajuste | saldo |
      | 3      | 13    |
      | -4     | 6     |

  Esquema do Cenário: Proteger o saldo contra ajuste nulo, negativo demais ou acima do máximo
    Dado uma campanha publicada com estoque de <saldo> unidades
    Quando a gestão movimenta <ajuste> unidades como "AJUSTE" com motivo "Contagem física"
    Então a operação deve ser recusada com "Movimentação inválida ou estoque insuficiente"
    E o estoque deve ser <saldo>

    Exemplos:
      | saldo      | ajuste |
      | 10         | 0      |
      | 10         | -11    |
      | 2147483647 | 1      |

  Esquema do Cenário: Exigir origem da doação e justificativa do ajuste com até 500 caracteres
    Dado uma campanha publicada
    Quando a gestão movimenta 3 unidades como "<tipo>" com motivo <motivo>
    Então a operação deve ser recusada com "máximo 500"

    Exemplos:
      | tipo   | motivo                     |
      | DOACAO | " "                        |
      | AJUSTE | " "                        |
      | DOACAO | um texto de 501 caracteres |
      | AJUSTE | um texto de 501 caracteres |
