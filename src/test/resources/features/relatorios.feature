# language: pt
Funcionalidade: Prestação de contas da gestão

  Cenário: Restringir a geração de relatórios à gestão
    Quando o voluntário salva o relatório "Balanço"
    Então o acesso deve ser negado
    E a operação deve ser recusada com "Relatório restrito à gestão"

  Cenário: Restringir a exclusão de relatórios à gestão
    Dado a gestão salva o relatório "Balanço"
    Quando o voluntário exclui o relatório salvo
    Então o acesso deve ser negado
    E o relatório salvo contém "Horas voluntárias: 0.0"

  Esquema do Cenário: Exigir título de até 120 caracteres ao salvar o relatório
    Quando a gestão salva o relatório <título>
    Então a operação deve ser recusada com "máximo 120"

    Exemplos:
      | título                     |
      | ""                         |
      | um texto de 121 caracteres |

  Cenário: Somar estoque, doações, entregas válidas e horas com agrupamento por unidade
    Dado uma campanha publicada com estoque de 10 unidades
    E doações em kg, g e kit, um ajuste e uma entrega estornada
    E um turno futuro com 1 vaga
    E que a presença do voluntário foi confirmada
    Quando a gestão salva o relatório "Balanço por unidade"
    Então o relatório salvo contém "Doações recebidas: 500 g; 15 kg; 2 kit"
    E o relatório salvo contém "Estoque atual: 500 g; 10 kg; 2 kit"
    E o relatório salvo contém "Itens entregues: 0 g; 3 kg; 0 kit"
    E o relatório salvo contém "Horas voluntárias: 4.0"

  Cenário: Mostrar unidades cadastradas sem atividade com total zero
    Quando a gestão salva o relatório "Sem movimentação"
    Então o relatório salvo contém "Doações recebidas: 0 kg"
    E o relatório salvo contém "Estoque atual: 0 kg"
    E o relatório salvo contém "Itens entregues: 0 kg"

  Cenário: Identificar ausência de itens ao salvar relatório
    Dado que o catálogo está vazio
    Quando a gestão salva o relatório "Sem catálogo"
    Então o relatório salvo contém "Estoque atual: Nenhum item cadastrado"

  Cenário: Preservar o balanço salvo quando o estoque muda
    Dado uma campanha publicada com estoque de 10 unidades
    E a gestão salva o relatório "Balanço inicial"
    Quando a gestão movimenta 3 unidades como "DOACAO" com motivo "Nova doação"
    E a gestão salva o relatório "Balanço atualizado"
    Então o relatório anterior preserva o seu conteúdo
    E o relatório salvo contém "Estoque atual: 13 kg"

  Cenário: Excluir apenas o relatório salvo
    Dado uma campanha publicada com estoque de 10 unidades
    E a gestão salva o relatório "Balanço"
    Quando a gestão exclui o relatório salvo
    Então o relatório foi excluído
    E o estoque deve ser 10
    E o histórico registra 10 unidades como "DOACAO" com motivo "Comunidade"
