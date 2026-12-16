package bowling;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SinglePlayerGameTest {

	private PartieMonoJoueur partie;

	@BeforeEach
	void setUp() {
		partie = new PartieMonoJoueur();
	}

	/**
	 * Si on envoie toutes les 20 boules dans la rigole, le score final est 0
	 */
	@Test
	void toutDansLaRigole() {
		lancerPlusieurs(20, 0);
		assertEquals(0, partie.score());
		assertTrue(partie.estTerminee());
	}

	@Test
	void uneQuilleAChaqueLancer() {
		lancerPlusieurs(20, 1);
		assertEquals(20, partie.score());
		assertTrue(partie.estTerminee());
	}

	@Test
	void unSpare() {
		faireUnSpare(); // 10 + 3
		partie.enregistreLancer(3); // 3
		assertEquals(16, partie.score());
		assertFalse(partie.estTerminee());
	}

	@Test
	void deuxStrikes() {
		faireUnStrike(); // 10 + 10 + 4
		faireUnStrike(); // 10 + 4 + 3
		partie.enregistreLancer(4); // 4
		partie.enregistreLancer(3); // 3
		assertEquals((10 + 10 + 4) + (10 + 4 + 3) + 4 + 3, partie.score());
	}

	@Test
	void testOneStrike() {
		faireUnStrike(); // 10 + 7
		assertEquals(2, partie.numeroTourCourant(), "On doit être au tour n°2");
		assertEquals(1, partie.numeroProchainLancer(), "On doit être à la boule n°1");
		partie.enregistreLancer(3);
		partie.enregistreLancer(4);
		assertEquals(10 + 7 + 3 + 4, partie.score());
		assertFalse(partie.estTerminee());
	}

	@Test
	void testPerfectGame() {
		// 12 boules à 10 points
		lancerPlusieurs(12, 10);
		assertEquals(300, partie.score());
		assertTrue(partie.estTerminee());
	}

	@Test
	void testTypicalGame() {
		lancerPlusieurs(8, 3); // 6 points aux 4 1° tours -> 24
		assertEquals(5, partie.numeroTourCourant()); // On est au tour n° 5
		faireUnStrike(); // 10 + 10
		faireUnSpare(); // 10 + 0
		lancerPlusieurs(6, 0); // 0 points aux 3 tours suivants
		lancerPlusieurs(3, 10); // 30 points au dernier tour
		assertTrue(partie.estTerminee());
		assertEquals(84, partie.score());
	}
	@Test
	void etatInitialDeLaPartie() {
		assertEquals(0, partie.score());
		assertFalse(partie.estTerminee());
		assertEquals(1, partie.numeroTourCourant());
		assertEquals(1, partie.numeroProchainLancer());
	}

	@Test
	void retourEnregistreLancerSelonLeTour() {
		// 1er lancer à 5 quilles : le tour continue (2e lancer)
		assertTrue(partie.enregistreLancer(5));
		assertEquals(1, partie.numeroTourCourant());
		assertEquals(2, partie.numeroProchainLancer());

		// 2e lancer à 3 quilles : le tour s'arrête, on passe au tour 2
		assertFalse(partie.enregistreLancer(3));
		assertEquals(2, partie.numeroTourCourant());
		assertEquals(1, partie.numeroProchainLancer());

		// Strike : le tour s'arrête immédiatement, on passe au tour 3
		assertFalse(partie.enregistreLancer(10));
		assertEquals(3, partie.numeroTourCourant());
		assertEquals(1, partie.numeroProchainLancer());
	}

	@Test
	void lancerInterditQuandLaPartieEstTerminee() {
		lancerPlusieurs(20, 0);
		assertTrue(partie.estTerminee());
		assertEquals(0, partie.numeroTourCourant());
		assertEquals(0, partie.numeroProchainLancer());

		assertThrows(IllegalStateException.class, () -> partie.enregistreLancer(5));
	}

	@Test
	void dixiemeTourAvecSparePuisBonus() {
		// 9 premiers tours : 0 quille (18 lancers)
		lancerPlusieurs(18, 0);
		assertEquals(10, partie.numeroTourCourant());

		// 10e tour : spare (6 + 4) -> 3e lancer autorisé
		assertTrue(partie.enregistreLancer(6));
		assertTrue(partie.enregistreLancer(4));
		assertFalse(partie.estTerminee());
		assertEquals(10, partie.numeroTourCourant());
		assertEquals(3, partie.numeroProchainLancer());

		// 3e lancer bonus : 5 quilles -> fin de partie
		assertFalse(partie.enregistreLancer(5));
		assertTrue(partie.estTerminee());
		assertEquals(0, partie.numeroTourCourant());
		assertEquals(0, partie.numeroProchainLancer());
		assertEquals(15, partie.score());
	}
	// Quelques methodes utilitaires pour faciliter l'écriture des tests
	private boolean lancerPlusieurs(int n, int quilles) {
		boolean leTourcontinue = false;
		for (int i = 0; i < n; i++) {
			leTourcontinue = partie.enregistreLancer(quilles);
		}
		return leTourcontinue;
	}

	private void faireUnSpare() {
		partie.enregistreLancer(7);
		partie.enregistreLancer(3);
	}

	private void faireUnStrike() {
		partie.enregistreLancer(10);
	}

}