package com.example.goodlink.core.domain.model.user;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

/** Modelo de usuário: campos obrigatórios e igualdade por valor. */
public class UserTest {

    @Test
    public void guardaOsCampos() {
        User u = new User("uid1", "Ana", "ana@exemplo.com");
        assertEquals("uid1", u.getId());
        assertEquals("Ana", u.getName());
        assertEquals("ana@exemplo.com", u.getEmail());
    }

    @Test
    public void igualdadePorValor() {
        User a = new User("uid1", "Ana", "ana@exemplo.com");
        assertEquals(a, new User("uid1", "Ana", "ana@exemplo.com"));
        assertEquals(a.hashCode(), new User("uid1", "Ana", "ana@exemplo.com").hashCode());
        assertNotEquals(a, new User("uid2", "Ana", "ana@exemplo.com"));
        assertNotEquals(a, "uid1");
    }

    @Test(expected = NullPointerException.class)
    public void idNuloEhRecusado() {
        new User(null, "Ana", "ana@exemplo.com");
    }

    @Test(expected = NullPointerException.class)
    public void emailNuloEhRecusado() {
        new User("uid1", "Ana", null);
    }
}
