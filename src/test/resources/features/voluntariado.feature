# language: pt
Funcionalidade: Agenda e participação nos turnos

  Cenário: Exigir campanha publicada para criar turno
    Quando a gestão cria um turno daqui a 60 minutos, de 120 minutos, com 2 vagas
    Então a operação deve ser recusada com "Campanha não está publicada"

  Esquema do Cenário: Aceitar os limites de duração e capacidade
    Dado uma campanha publicada
    Quando a gestão cria um turno daqui a 60 minutos, de 1440 minutos, com <capacidade> vagas
    Então o turno fica "ABERTO" com <capacidade> vagas

    Exemplos:
      | capacidade |
      | 1          |
      | 1000       |

  Esquema do Cenário: Recusar início fora do futuro ou término que não sucede o início
    Dado uma campanha publicada
    Quando a gestão cria um turno daqui a <início> minutos, de <duração> minutos, com 2 vagas
    Então a operação deve ser recusada com "Datas do turno inválidas"

    Exemplos:
      | início | duração |
      | -1     | 120     |
      | 0      | 120     |
      | 60     | 0       |
      | 60     | -1      |

  Esquema do Cenário: Exigir data de início e de término
    Dado uma campanha publicada
    Quando a gestão cria um turno sem <data>
    Então a operação deve ser recusada com "Datas do turno inválidas"

    Exemplos:
      | data    |
      | início  |
      | término |

  Cenário: Recusar turno com um minuto além das 24 horas
    Dado uma campanha publicada
    Quando a gestão cria um turno daqui a 60 minutos, de 1441 minutos, com 2 vagas
    Então a operação deve ser recusada com "Turno deve durar até 24 horas"

  Esquema do Cenário: Recusar turnos fora do limite de vagas
    Dado uma campanha publicada
    Quando a gestão cria um turno daqui a 60 minutos, de 120 minutos, com <capacidade> vagas
    Então a operação deve ser recusada com "Capacidade deve estar entre 1 e 1000"

    Exemplos:
      | capacidade |
      | 0          |
      | 1001       |

  Cenário: Reservar criação de turnos à gestão
    Dado uma campanha publicada
    Quando o voluntário cria um turno daqui a 60 minutos, de 120 minutos, com 2 vagas
    Então o acesso deve ser negado

  Esquema do Cenário: Impedir que voluntários editem ou finalizem turnos
    Dado uma campanha publicada
    E um turno futuro com 2 vagas
    Quando o voluntário <ação>
    Então o acesso deve ser negado

    Exemplos:
      | ação                                  |
      | altera o título do turno para "Novo"  |
      | cancela o turno                       |
      | conclui o turno                       |

  Esquema do Cenário: Exigir título de até 120 caracteres
    Dado uma campanha publicada
    E um turno futuro com 2 vagas
    Quando a gestão altera o título do turno para <título>
    Então a operação deve ser recusada com "máximo 120"

    Exemplos:
      | título                     |
      | ""                         |
      | um texto de 121 caracteres |

  Cenário: Manter capacidade suficiente para os já inscritos
    Dado uma campanha publicada
    E um turno futuro com 2 vagas
    E que o voluntário já se inscreveu no turno
    E que a outra voluntária já se inscreveu no turno
    Quando a gestão altera a capacidade do turno para 1 vaga
    Então a operação deve ser recusada com "Capacidade menor que inscrições existentes"
    E o turno fica "ABERTO" com 2 vagas
    E há 2 inscrições ativas

  Cenário: Impedir edição do turno cancelado
    Dado uma campanha publicada
    E um turno futuro com 2 vagas
    E a gestão cancela o turno
    Quando a gestão altera o título do turno para "Mudança"
    Então a operação deve ser recusada com "Turno não está aberto"

  Cenário: Impedir a edição que causaria sobreposição de turnos de um inscrito
    Dado uma campanha publicada
    E um turno futuro com 2 vagas
    E outro turno que começa 240 minutos após o primeiro
    E que o voluntário já se inscreveu no turno
    E que o voluntário já se inscreveu no outro turno
    Quando a gestão desloca o turno original em 60 minutos
    Então a operação deve ser recusada com "Conflito com outro turno"
    E há 2 inscrições ativas

  Cenário: Impedir conclusão antes do término
    Dado uma campanha publicada
    E um turno futuro com 2 vagas
    Quando a gestão conclui o turno
    Então a operação deve ser recusada com "Aguarde o término"
    E o turno fica "ABERTO" com 2 vagas

  Cenário: Aguardar o término para concluir o turno
    Dado uma campanha publicada
    E um turno futuro com 2 vagas
    E que o turno já terminou
    Quando a gestão conclui o turno
    Então o turno fica "CONCLUIDO" com 2 vagas

  Cenário: Finalizar um turno somente uma vez
    Dado uma campanha publicada
    E um turno futuro com 2 vagas
    E a gestão cancela o turno
    Quando a gestão cancela o turno
    Então a operação deve ser recusada com "Turno já finalizado"

  Cenário: Cancelar inscrições quando a gestão cancela o turno
    Dado uma campanha publicada
    E um turno futuro com 2 vagas
    E que o voluntário já se inscreveu no turno
    E que a outra voluntária já se inscreveu no turno
    Quando a gestão cancela o turno
    Então o turno fica "CANCELADO" com 2 vagas
    E a inscrição fica "CANCELADA" com 0 horas
    E há 0 inscrições ativas

  Cenário: Inscrever voluntário aprovado em turno com vaga
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    Quando o voluntário se inscreve no turno
    Então a inscrição fica "INSCRITO" com 0 horas
    E há 1 inscrição ativa

  Cenário: Rejeitar inscrição de cadastro pendente
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E um voluntário com cadastro pendente
    Quando o voluntário se inscreve no turno
    Então a operação deve ser recusada com "não aprovado"
    E há 0 inscrições ativas

  Cenário: Rejeitar nova inscrição quando a última vaga está ocupada
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E que o voluntário já se inscreveu no turno
    Quando a outra voluntária se inscreve no turno
    Então a operação deve ser recusada com "Turno lotado"
    E há 1 inscrição ativa

  Cenário: Impedir inscrição duplicada mesmo com vaga disponível
    Dado uma campanha publicada
    E um turno futuro com 2 vagas
    E que o voluntário já se inscreveu no turno
    Quando o voluntário se inscreve no turno
    Então a operação deve ser recusada com "Inscrição já existe"
    E há 1 inscrição ativa

  Cenário: Impedir inscrição quando o turno já começou
    Dado uma campanha publicada
    E um turno futuro com 2 vagas
    E que o turno já começou
    Quando o voluntário se inscreve no turno
    Então a operação deve ser recusada com "Turno indisponível"

  Cenário: Impedir inscrição em turno cancelado
    Dado uma campanha publicada
    E um turno futuro com 2 vagas
    E a gestão cancela o turno
    Quando o voluntário se inscreve no turno
    Então a operação deve ser recusada com "Turno indisponível"

  Cenário: Impedir inscrição em campanha encerrada
    Dado uma campanha publicada
    E um turno futuro com 2 vagas
    E a gestão cancela o turno
    E a gestão encerra a campanha
    Quando o voluntário se inscreve no turno
    Então a operação deve ser recusada com "Campanha não está publicada"

  Cenário: Impedir inscrição em turnos com horários sobrepostos
    Dado uma campanha publicada
    E um turno futuro com 2 vagas
    E outro turno que começa 60 minutos após o primeiro
    E que o voluntário já se inscreveu no turno
    Quando o voluntário se inscreve no outro turno
    Então a operação deve ser recusada com "Conflito com outro turno"
    E há 1 inscrição ativa

  Cenário: Permitir turnos consecutivos sem sobreposição
    Dado uma campanha publicada
    E um turno futuro com 2 vagas
    E outro turno que começa 240 minutos após o primeiro
    E que o voluntário já se inscreveu no turno
    Quando o voluntário se inscreve no outro turno
    Então a operação deve ser concluída
    E há 2 inscrições ativas

  Cenário: Cancelar antes do início libera a vaga e permite reinscrição
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E que o voluntário já se inscreveu no turno
    Quando o voluntário cancela a inscrição
    Então a inscrição fica "CANCELADA" com 0 horas
    E há 0 inscrições ativas
    Quando o voluntário se inscreve no turno
    Então a inscrição fica "INSCRITO" com 0 horas
    E a reinscrição reutiliza o registro original

  Cenário: Permitir cancelamento pela gestão
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E que o voluntário já se inscreveu no turno
    Quando a gestão cancela a inscrição
    Então a inscrição fica "CANCELADA" com 0 horas

  Cenário: Impedir cancelamento de inscrição de outra pessoa
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E que o voluntário já se inscreveu no turno
    Quando a outra voluntária cancela a inscrição
    Então o acesso deve ser negado
    E a inscrição fica "INSCRITO" com 0 horas

  Cenário: Impedir cancelamento após o início
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E que o voluntário já se inscreveu no turno
    E que o turno já começou
    Quando o voluntário cancela a inscrição
    Então a operação deve ser recusada com "não pode mais ser cancelada"

  Cenário: Confirmar presença somente após concluir o turno
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E que o voluntário já se inscreveu no turno
    E que o turno já terminou
    Quando a gestão marca presença
    Então a operação deve ser recusada com "exige turno concluído"
    E a inscrição fica "INSCRITO" com 0 horas

  Cenário: Confirmar presença soma as horas de duração do turno
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E que o voluntário já se inscreveu no turno
    E que o turno já terminou
    E a gestão conclui o turno
    Quando a gestão marca presença
    Então a inscrição fica "PRESENTE" com 4 horas

  Cenário: Marcar ausência sem creditar horas
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E que o voluntário já se inscreveu no turno
    E que o turno já terminou
    E a gestão conclui o turno
    Quando a gestão marca ausência
    Então a inscrição fica "AUSENTE" com 0 horas

  Cenário: Impedir alteração de uma presença já registrada
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E que a presença do voluntário foi confirmada
    Quando a gestão marca ausência
    Então a operação deve ser recusada com "inscrição pendente"
    E a inscrição fica "PRESENTE" com 4 horas

  Cenário: Reservar à gestão a confirmação da presença
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E que o voluntário já se inscreveu no turno
    E que o turno já terminou
    E a gestão conclui o turno
    Quando o voluntário marca presença
    Então o acesso deve ser negado
    E a inscrição fica "INSCRITO" com 0 horas

  Esquema do Cenário: Exigir escolha explícita de presença ou ausência
    Dado uma campanha publicada
    E um turno futuro com 1 vaga
    E que o voluntário já se inscreveu no turno
    E que o turno já terminou
    E a gestão conclui o turno
    Quando a gestão envia a presença '<json>' pela API
    Então a API exige escolher presença ou ausência
    E a inscrição fica "INSCRITO" com 0 horas

    Exemplos:
      | json              |
      | {}                |
      | {"attended":null} |
