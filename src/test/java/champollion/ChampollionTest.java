package champollion;

import org.junit.jupiter.api.*;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class ChampollionTest {
    Enseignant untel;
    UE uml, java;
    Salle s;

    @BeforeEach
    public void setUp() {
        untel = new Enseignant("untel", "untel@gmail.com");
        uml = new UE("UML");
        java = new UE("Java");
        s = new Salle("101", 50);
    }

    @Test
    public void testNouvelEnseignantSansService() {
        assertEquals(0, untel.heuresPrevues(), "Un nouvel enseignant n'a pas d'heures prévues");
    }

    @Test
    public void testAjouteHeures() {
        // 10h de CM pour UML
        untel.ajouteEnseignement(uml, 10, 0, 0);
        assertEquals(15, untel.heuresPrevues(), "10h de CM valent 15h équivalent TD");

        // 20h de TD pour UML
        untel.ajouteEnseignement(uml, 0, 20, 0);
        assertEquals(15 + 20, untel.heuresPrevues(), "20h de TD valent 20h équivalent TD");

        // 10h de TP pour UML
        untel.ajouteEnseignement(uml, 0, 0, 10);
        assertEquals(15 + 20 + 8, untel.heuresPrevues(), "10h de TP valent 7.5h équivalent TD, arrondi à 8");
    }

    @Test
    public void testHeuresPrevuesPourUE() {
        untel.ajouteEnseignement(uml, 10, 20, 10);
        untel.ajouteEnseignement(java, 5, 10, 5);
        assertEquals(43, untel.heuresPrevuesPourUE(uml));
        assertEquals(22, untel.heuresPrevuesPourUE(java));
    }

    @Test
    public void testEnSousService() {
        untel.ajouteEnseignement(uml, 50, 50, 50);
        assertTrue(untel.enSousService());
        untel.ajouteEnseignement(java, 50, 50, 50);
        assertFalse(untel.enSousService());
    }

    @Test
    public void testResteAPlanifier() throws Exception {
        untel.ajouteEnseignement(uml, 10, 20, 30);
        Intervention i = new Intervention(new Date(), 2, 10, s, uml, TypeIntervention.CM);
        untel.ajouteIntervention(i);
        assertEquals(8, untel.resteAPlanifier(uml, TypeIntervention.CM));
        assertEquals(20, untel.resteAPlanifier(uml, TypeIntervention.TD));
        assertEquals(30, untel.resteAPlanifier(uml, TypeIntervention.TP));
    }

    @Test
    public void testAjouteIntervention() throws Exception {
        untel.ajouteEnseignement(uml, 10, 20, 30);
        Intervention i = new Intervention(new Date(), 2, 10, s, uml, TypeIntervention.CM);
        untel.ajouteIntervention(i);
        assertEquals(1, untel.getInterventions().size());
    }

    @Test
    public void testAjouteInterventionDepassement() {
        untel.ajouteEnseignement(uml, 1, 0, 0);
        Intervention i = new Intervention(new Date(), 2, 10, s, uml, TypeIntervention.CM);
        assertThrows(Exception.class, () -> untel.ajouteIntervention(i));
    }

    @Test
    public void testResteAPlanifierAvecAnnulation() throws Exception {
        untel.ajouteEnseignement(uml, 10, 20, 30);
        Intervention i = new Intervention(new Date(), 2, 10, s, uml, TypeIntervention.CM);
        untel.ajouteIntervention(i);
        i.setAnnulee(true);
        assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.CM));
    }
}
