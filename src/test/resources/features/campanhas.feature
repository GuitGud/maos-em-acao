# language: pt
Funcionalidade: Ciclo de vida das campanhas

  Cenário: Criar uma campanha em rascunho
    Quando a gestão cria uma campanha de nome " Inverno Solidário " e descrição "Entrega de agasalhos"
    Então a operação deve ser concluída
    E a campanha está "RASCUNHO"
    E a campanha tem o nome "Inverno Solidário"

  Esquema do Cenário: Exigir nome e descrição dentro dos limites de tamanho
    Quando a gestão cria uma campanha de nome <nome> e descrição <descrição>
    Então a operação deve ser recusada com "máximo <limite>"

    Exemplos:
      | nome                       | descrição                   | limite |
      | ""                         | "Doar alimentos"            | 120    |
      | "Coleta solidária"          | ""                          | 2000   |
      | um texto de 121 caracteres | "Doar alimentos"            | 120    |
      | "Coleta solidária"          | um texto de 2001 caracteres | 2000   |

  Esquema do Cenário: Reservar a gestão de campanhas a gestores
    Dado uma campanha publicada
    Quando o voluntário <ação>
    Então o acesso deve ser negado

    Exemplos:
      | ação                                                           |
      | cria uma campanha de nome "Coleta" e descrição "Doar alimentos" |
      | edita a campanha para "Coleta"                                 |
      | define a meta do item em 40 unidades                          |
      | publica a campanha                                             |
      | encerra a campanha                                             |

  Cenário: Editar uma campanha publicada
    Dado uma campanha publicada
    Quando a gestão edita a campanha para "Novo nome"
    Então a campanha tem o nome "Novo nome"
    E a campanha está "PUBLICADA"

  Cenário: Exigir necessidades antes de publicar
    Quando a gestão publica a campanha
    Então a operação deve ser recusada com "necessidade"
    E a campanha está "RASCUNHO"

  Cenário: Publicar um rascunho com necessidade
    Dado a gestão define a meta do item em 20 unidades
    Quando a gestão publica a campanha
    Então a campanha está "PUBLICADA"

  Cenário: Publicar somente campanhas em rascunho
    Dado uma campanha publicada
    Quando a gestão publica a campanha
    Então a operação deve ser recusada com "Somente rascunhos"

  Cenário: Substituir a meta do item na mesma campanha
    Dado uma campanha publicada
    Quando a gestão define a meta do item em 25 unidades
    Então há uma única necessidade para o item com meta de 25 unidades

  Esquema do Cenário: Exigir meta positiva para a necessidade
    Quando a gestão define a meta do item em <meta> unidades
    Então a operação deve ser recusada com "Meta deve ser positiva"

    Exemplos:
      | meta |
      | 0    |
      | -1   |

  Cenário: Definir necessidades somente para itens cadastrados
    Quando a gestão define uma meta para um item ausente
    Então a operação deve ser recusada com "Registro não encontrado"

  Cenário: Encerrar somente campanha publicada
    Quando a gestão encerra a campanha
    Então a operação deve ser recusada com "deve estar publicada"
    E a campanha está "RASCUNHO"

  Cenário: Impedir encerramento com turnos abertos
    Dado uma campanha publicada
    E um turno futuro com 2 vagas
    Quando a gestão encerra a campanha
    Então a operação deve ser recusada com "turnos abertos"
    E a campanha está "PUBLICADA"

  Cenário: Encerrar após cancelar os turnos
    Dado uma campanha publicada
    E um turno futuro com 2 vagas
    Quando a gestão cancela o turno
    E a gestão encerra a campanha
    Então a campanha está "ENCERRADA"

  Cenário: Impedir a edição após encerrar
    Dado uma campanha encerrada
    Quando a gestão edita a campanha para "Coleta reaberta"
    Então a operação deve ser recusada com "encerrada não pode ser editada"

  Cenário: Impedir mudanças na necessidade de uma campanha encerrada
    Dado uma campanha encerrada
    Quando a gestão define a meta do item em 25 unidades
    Então a operação deve ser recusada com "Campanha encerrada"
    E há uma única necessidade para o item com meta de 100 unidades
