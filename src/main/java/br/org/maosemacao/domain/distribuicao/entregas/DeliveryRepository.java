package br.org.maosemacao.domain.distribuicao.entregas;

import java.util.List;

public interface DeliveryRepository {
    Delivery getDelivery(long id);
    Delivery lockDelivery(long id);
    List<Delivery> deliveries();
    Delivery saveDelivery(Delivery delivery);
}
