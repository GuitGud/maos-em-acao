package br.org.maosemacao.infrastructure;
import br.org.maosemacao.domain.Rule;
import br.org.maosemacao.domain.campanhas.gestaocampanha.Campaign;
import br.org.maosemacao.domain.campanhas.gestaocampanha.CampaignService;
import br.org.maosemacao.domain.estoque.inventario.Item;
import br.org.maosemacao.domain.estoque.inventario.ItemService;
import br.org.maosemacao.domain.voluntariado.agenda.Shift;
import br.org.maosemacao.domain.voluntariado.agenda.ShiftService;
import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import br.org.maosemacao.domain.voluntariado.pessoas.VolunteerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
@Component
public class Bootstrap implements CommandLineRunner {
    private final VolunteerRepository people;
    private final CampaignService campaigns;
    private final ItemService inventory;
    private final ShiftService agenda;
    private final PasswordEncoder passwords;
    @Value("${app.admin.email}") String email;
    @Value("${app.admin.password}") String password;
    @Value("${app.demo}") boolean demo;
    public Bootstrap(VolunteerRepository people, CampaignService campaigns, ItemService inventory,
                     ShiftService agenda, PasswordEncoder passwords) {
        this.people = people;
        this.campaigns = campaigns;
        this.inventory = inventory;
        this.agenda = agenda;
        this.passwords = passwords;
    }
    @Transactional public void run(String... args) {
        if(!people.volunteers().isEmpty()) return;
        if(password.isBlank()) {
            if(!demo) { System.out.println("Defina ADMIN_PASSWORD (mínimo 12 caracteres) para criar a conta gestora, ou DEMO_MODE=true para demonstração local."); return; }
            password="DemoGestor2026!";
        }
        Rule.require(password.length()>=12,"ADMIN_PASSWORD deve ter ao menos 12 caracteres");
        Volunteer admin=people.saveVolunteer(new Volunteer(null,"Gestão Mãos em Ação",email.toLowerCase(),passwords.encode(password),true,"ADMIN"));
        if(!demo) return;
        Volunteer vol=people.saveVolunteer(new Volunteer(null,"Ana Voluntária","ana@example.test",passwords.encode("DemoVoluntario2026!"),true,"VOLUNTEER"));
        Item rice=inventory.create(admin,"Arroz","kg"); Item beans=inventory.create(admin,"Feijão","kg"); inventory.create(admin,"Kit de higiene","kit");
        Campaign c=campaigns.create(admin,"Alimento na mesa","Uma rede de cuidado para levar alimentos a quem mais precisa. Participe da coleta, organização e distribuição.");
        campaigns.setNeed(admin,c.id(),rice.id(),300); campaigns.setNeed(admin,c.id(),beans.id(),200); campaigns.publish(admin,c.id());
        inventory.move(admin,c.id(),rice.id(),120,"DOACAO","Arrecadação comunitária de demonstração");
        inventory.move(admin,c.id(),beans.id(),80,"DOACAO","Parceiros da comunidade (demonstração)");
        LocalDateTime start=LocalDateTime.now(Clock.systemUTC()).plusDays(2).withHour(12).withMinute(0).withSecond(0).withNano(0);
        Shift s=agenda.create(admin,c.id(),"Organização e montagem de cestas",start,start.plusHours(3),12); agenda.enroll(vol,s.id());
        campaigns.create(admin,"Cuidado que aquece","Campanha de acolhimento e doação de kits para instituições da comunidade.");
    }
}
