package br.org.maosemacao.domain.estoque.inventario;

import java.util.List;

public interface ItemRepository {
    Item getItem(long id);
    Item lockItem(long id);
    List<Item> items();
    Item saveItem(Item item);
    List<Movement> movements();
    Movement saveMovement(Movement movement);
}
