# language: pt
Funcionalidade: Notificar participantes e registrar leitura

  Esquema do Cenário: Avisar inscritos sobre mudanças de turno
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E que o voluntário já se inscreveu no turno
    Quando a gestão <ação>
    Então o voluntário recebe um único aviso não lido sobre "<aviso>"

    Exemplos:
      | ação                                 | aviso           |
      | altera o título do turno para "Novo" | Turno alterado  |
      | cancela o turno                     | Turno cancelado |

  Cenário: Avisar inscritos sobre conclusão do turno
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E que o voluntário já se inscreveu no turno
    E que o turno já terminou
    Quando a gestão conclui o turno
    Então o voluntário recebe um único aviso não lido sobre "Turno concluído"

  Cenário: Avisar um participante uma vez mesmo que esteja em dois turnos da campanha
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E outro turno que começa 240 minutos após o primeiro
    E que o voluntário já se inscreveu no turno
    E que o voluntário já se inscreveu no outro turno
    Quando a gestão edita a campanha para "Campanha ampliada"
    Então o voluntário recebe um único aviso não lido sobre "Campanha atualizada"

  Cenário: Avisar inscritos sobre alterações de necessidades
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E que o voluntário já se inscreveu no turno
    Quando a gestão define a meta do item em 80 unidades
    Então o voluntário recebe um único aviso não lido sobre "Necessidades atualizadas"

  Cenário: Avisar participantes sobre o encerramento
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E que o voluntário já se inscreveu no turno
    E a gestão cancela o turno
    Quando a gestão encerra a campanha
    Então o voluntário recebe um único aviso não lido sobre "Campanha encerrada"

  Esquema do Cenário: Registrar leitura pelo destinatário ou pela gestão
    Dado um voluntário com cadastro pendente
    E a gestão aprova o voluntário
    Quando <pessoa> marca o aviso como lido
    Então o aviso do voluntário está lido

    Exemplos:
      | pessoa       |
      | o voluntário |
      | a gestão     |

  Cenário: Impedir leitura por outra voluntária
    Dado um voluntário com cadastro pendente
    E a gestão aprova o voluntário
    Quando a outra voluntária marca o aviso como lido
    Então o acesso deve ser negado
    E o voluntário recebe um único aviso não lido sobre "cadastro foi aprovado"
