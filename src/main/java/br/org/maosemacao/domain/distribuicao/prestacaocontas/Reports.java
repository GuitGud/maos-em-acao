package br.org.maosemacao.domain.distribuicao.prestacaocontas;

import br.org.maosemacao.domain.Rule;
import br.org.maosemacao.domain.distribuicao.entregas.Delivery;
import br.org.maosemacao.domain.distribuicao.entregas.DeliveryBook;
import br.org.maosemacao.domain.distribuicao.entregas.DeliveryRepository;
import br.org.maosemacao.domain.estoque.inventario.Item;
import br.org.maosemacao.domain.estoque.inventario.ItemRepository;
import br.org.maosemacao.domain.estoque.inventario.Movement;
import br.org.maosemacao.domain.voluntariado.agenda.Registration;
import br.org.maosemacao.domain.voluntariado.agenda.ShiftRepository;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import java.util.*;
import java.util.stream.Collectors;
public interface Reports {
    String generate(Volunteer actor);
    class Summary implements Reports {
        private final ItemRepository inventory;
        private final DeliveryRepository distribution;
        private final ShiftRepository agenda;

        public Summary(ItemRepository inventory, DeliveryRepository distribution, ShiftRepository agenda) {
            this.inventory = inventory;
            this.distribution = distribution;
            this.agenda = agenda;
        }

        @Override
        public String generate(Volunteer actor) {
            Map<Long,Item> items=new HashMap<>();
            Map<String,Long> donated=new TreeMap<>(), stock=new TreeMap<>(), delivered=new TreeMap<>();
            for(Item item:inventory.items()) {
                items.put(item.id(),item);
                donated.putIfAbsent(item.unit(),0L);
                delivered.putIfAbsent(item.unit(),0L);
                stock.merge(item.unit(),(long)item.balance(),Long::sum);
            }
            for(Movement m:inventory.movements()) if(m.kind().equals("DOACAO"))
                donated.merge(items.get(m.itemId()).unit(),(long)m.quantity(),Long::sum);
            for(Delivery d:new DeliveryBook(distribution.deliveries())) if(d.status().equals("ENTREGUE"))
                delivered.merge(items.get(d.itemId()).unit(),(long)d.quantity(),Long::sum);
            double hours=agenda.registrations().stream().mapToDouble(Registration::hours).sum();
            return "Doações recebidas: " + format(donated) + "\nEstoque atual: " + format(stock) + "\nItens entregues: " + format(delivered) + "\nHoras voluntárias: " + hours;
        }
        private String format(Map<String,Long> totals) {
            if(totals.isEmpty()) return "Nenhum item cadastrado";
            return totals.entrySet().stream().map(e->e.getValue()+" "+e.getKey()).collect(Collectors.joining("; "));
        }
    }
    class AccessProxy implements Reports {
        private final Reports target;
        public AccessProxy(Reports target) { this.target=target; }
        public String generate(Volunteer actor) {
            if(!actor.isAdmin()) throw new Rule("Relatório restrito à gestão",403);
            return target.generate(actor);
        }
    }
}
