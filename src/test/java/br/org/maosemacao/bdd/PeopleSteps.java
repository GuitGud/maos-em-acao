package br.org.maosemacao.bdd;

import br.org.maosemacao.domain.voluntariado.pessoas.Volunteer;
import br.org.maosemacao.domain.voluntariado.pessoas.VolunteerBadge;
import br.org.maosemacao.domain.voluntariado.pessoas.VolunteerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class PeopleSteps {
    private final Steps data;
    private final VolunteerService people;
    private final MockMvc mvc;
    private final ObjectMapper json;
    private final PasswordEncoder passwords;
    private MvcResult result;
    private MockHttpSession session;
    private String badge;

    public PeopleSteps(Steps data, VolunteerService people, MockMvc mvc, ObjectMapper json, PasswordEncoder passwords) {
        this.data = data;
        this.people = people;
        this.mvc = mvc;
        this.json = json;
        this.passwords = passwords;
    }

    @Dado("uma conta cadastrada com e-mail {string} e senha {string}")
    public void registered(String email, String password) throws Exception {
        signup("Pessoa voluntária", email, password);
        status().isOk().match(result);
    }

    @Quando("é solicitado cadastro com nome {texto}, e-mail {string} e senha {texto}")
    public void signup(String name, String email, String password) throws Exception {
        result = mvc.perform(post("/api/register").with(csrf()).contentType("application/json")
                .content(json.writeValueAsString(Map.of("name", name, "email", email, "password", password)))).andReturn();
    }

    @Quando("é solicitado cadastro com uma senha de {int} caracteres multibyte")
    public void unicodePassword(int length) throws Exception {
        signup("Pessoa voluntária", "novo@test.local", "é".repeat(length));
    }

    @Quando("a pessoa entra com e-mail {string} e senha {string}")
    public void login(String email, String password) throws Exception {
        result = mvc.perform(post("/api/login").with(csrf()).param("email", email).param("password", password)).andReturn();
        session = (MockHttpSession) result.getRequest().getSession(false);
    }

    @Quando("a pessoa encerra a sessão")
    public void logout() throws Exception {
        assertThat(session).isNotNull();
        result = mvc.perform(post("/api/logout").with(csrf()).session(session)).andReturn();
    }

    @Quando("{ator} aprova o voluntário")
    public void approve(Volunteer actor) {
        data.attempt(() -> data.volunteer = people.approve(actor, data.volunteer.id()));
    }

    @Quando("o voluntário altera o próprio nome para {texto}")
    public void editProfile(String name) {
        data.attempt(() -> people.updateProfile(data.volunteer, name));
    }

    @Quando("o sistema calcula o selo para {int} horas confirmadas")
    public void badge(int hours) {
        badge = VolunteerBadge.forHours(hours);
    }

    @Entao("o selo é {string}")
    public void badgeIs(String expected) {
        assertThat(badge).isEqualTo(expected);
    }

    @Entao("a API responde com {int}")
    public void responseStatus(int expected) throws Exception {
        status().is(expected).match(result);
    }

    @Entao("a API informa {string}")
    public void message(String expected) throws Exception {
        assertThat(result.getResponse().getContentAsString(StandardCharsets.UTF_8)).contains(expected);
    }

    @Entao("o cadastro de {string} fica pendente com a senha {string} protegida")
    public void pending(String email, String plainPassword) throws Exception {
        assertThat(data.store.all(Volunteer.class)).filteredOn(v -> v.email().equals(email)).singleElement().satisfies(v -> {
            assertThat(v.approved()).isFalse();
            assertThat(v.role()).isEqualTo("VOLUNTEER");
            assertThat(v.passwordHash()).isNotEqualTo(plainPassword);
            assertThat(passwords.matches(plainPassword, v.passwordHash())).isTrue();
        });
        jsonPath("$.email").value(email).match(result);
        jsonPath("$.approved").value(false).match(result);
        jsonPath("$.passwordHash").doesNotExist().match(result);
    }

    @Entao("a sessão dá acesso ao painel de {string}")
    public void seesOwnPanel(String email) throws Exception {
        assertThat(session).isNotNull();
        mvc.perform(get("/api/state").session(session)).andExpect(status().isOk()).andExpect(jsonPath("$.me.email").value(email));
    }

    @Entao("a sessão anterior é encerrada e o painel exige acesso autenticado")
    public void sessionEnded() throws Exception {
        assertThat(session.isInvalid()).isTrue();
        mvc.perform(get("/api/state")).andExpect(status().isUnauthorized());
    }

    @Entao("o voluntário está aprovado")
    public void approved() {
        assertThat(data.store.get(Volunteer.class, data.volunteer.id()).approved()).isTrue();
    }

    @Entao("somente o nome do voluntário passa a ser {string}")
    public void profile(String name) {
        Volunteer before = data.volunteer;
        assertThat(data.store.get(Volunteer.class, before.id())).isEqualTo(new Volunteer(before.id(), name,
                before.email(), before.passwordHash(), before.approved(), before.role()));
        assertThat(data.store.get(Volunteer.class, data.other.id())).isEqualTo(data.other);
    }
}
