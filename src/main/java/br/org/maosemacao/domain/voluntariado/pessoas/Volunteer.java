package br.org.maosemacao.domain.voluntariado.pessoas;

import br.org.maosemacao.domain.Rule;

public record Volunteer(Long id, String name, String email, String passwordHash, boolean approved, String role) {

    public boolean isAdmin() {
        return role.equals("ADMIN");
    }

    public void requireAdmin() {
        if (!isAdmin()) throw new Rule("Acesso restrito à gestão", 403);
    }

    public void requireOwner(long ownerId) {
        if (!isAdmin() && id != ownerId) throw new Rule("Acesso não autorizado", 403);
    }
}
