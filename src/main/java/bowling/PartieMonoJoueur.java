package bowling;

/**
 * Cette classe a pour but d'enregistrer le nombre de quilles abattues lors des
 * lancers successifs d'<b>un seul et même</b> joueur, et de calculer le score
 * final de ce joueur
 */
public class PartieMonoJoueur {

	private static final int NOMBRE_TOURS = 10;
	private static final int NOMBRE_QUILLES = 10;

	// Au maximum 21 lancers dans une partie (9 tours de 2 lancers + 3 lancers au 10e tour)
	private final int[] lancers = new int[21];
	private int totalLancers = 0;

	private int tourCourant = 1;
	private int lancerDansLeTour = 1;
	private int quillesRestantesDansLeTour = NOMBRE_QUILLES;
	private boolean terminee = false;

	/**
	 * Constructeur
	 */
	public PartieMonoJoueur() {
	}

	/**
	 * Cette méthode doit être appelée à chaque lancer de boule
	 *
	 * @param nombreDeQuillesAbattues le nombre de quilles abattues lors de ce lancer
	 * @throws IllegalStateException si la partie est terminée
	 * @return vrai si le joueur doit lancer à nouveau pour continuer son tour, faux sinon
	 */
	public boolean enregistreLancer(int nombreDeQuillesAbattues) {
		if (terminee) {
			throw new IllegalStateException("La partie est déjà terminée.");
		}
		if (nombreDeQuillesAbattues < 0 || nombreDeQuillesAbattues > quillesRestantesDansLeTour) {
			throw new IllegalArgumentException("Nombre de quilles invalide : " + nombreDeQuillesAbattues);
		}

		lancers[totalLancers++] = nombreDeQuillesAbattues;

		// Cas des tours 1 à 9
		if (tourCourant < NOMBRE_TOURS) {
			if (lancerDansLeTour == 1) {
				if (nombreDeQuillesAbattues == NOMBRE_QUILLES) {
					// Strike : on passe directement au tour suivant
					passerAuTourSuivant();
					return false;
				} else {
					// On passe au 2e lancer du même tour
					quillesRestantesDansLeTour -= nombreDeQuillesAbattues;
					lancerDansLeTour = 2;
					return true;
				}
			} else {
				// Fin du 2e lancer
				passerAuTourSuivant();
				return false;
			}
		}

		// Cas particulier du 10e tour
		if (lancerDansLeTour == 1) {
			lancerDansLeTour = 2;
			if (nombreDeQuillesAbattues == NOMBRE_QUILLES) {
				// Strike au 1er lancer : on remet 10 quilles pour le 2e lancer
				quillesRestantesDansLeTour = NOMBRE_QUILLES;
			} else {
				quillesRestantesDansLeTour -= nombreDeQuillesAbattues;
			}
			return true;
		} else if (lancerDansLeTour == 2) {
			int premierLancerDuTour10 = lancers[totalLancers - 2];
			if (premierLancerDuTour10 == NOMBRE_QUILLES || premierLancerDuTour10 + nombreDeQuillesAbattues == NOMBRE_QUILLES) {
				// Strike au 1er lancer OU Spare au 2e lancer -> droit à un 3e lancer bonus
				lancerDansLeTour = 3;
				if (nombreDeQuillesAbattues == NOMBRE_QUILLES || premierLancerDuTour10 + nombreDeQuillesAbattues == NOMBRE_QUILLES) {
					quillesRestantesDansLeTour = NOMBRE_QUILLES;
				} else {
					quillesRestantesDansLeTour -= nombreDeQuillesAbattues;
				}
				return true;
			} else {
				// Ni strike ni spare : la partie s'arrête après le 2e lancer
				terminerPartie();
				return false;
			}
		} else {
			// Fin du 3e lancer au 10e tour
			terminerPartie();
			return false;
		}
	}

	private void passerAuTourSuivant() {
		tourCourant++;
		lancerDansLeTour = 1;
		quillesRestantesDansLeTour = NOMBRE_QUILLES;
	}

	private void terminerPartie() {
		terminee = true;
		tourCourant = 0;
		lancerDansLeTour = 0;
	}

	/**
	 * Cette méthode donne le score du joueur.
	 * Si la partie n'est pas terminée, on considère que les lancers restants
	 * abattent 0 quille.
	 * @return Le score du joueur
	 */
	public int score() {
		int scoreTotal = 0;
		int indexLancer = 0;

		for (int tour = 0; tour < NOMBRE_TOURS; tour++) {
			if (indexLancer >= totalLancers) {
				break;
			}

			if (estStrike(indexLancer)) {
				scoreTotal += 10 + bonusStrike(indexLancer);
				indexLancer += 1;
			} else if (estSpare(indexLancer)) {
				scoreTotal += 10 + bonusSpare(indexLancer);
				indexLancer += 2;
			} else {
				scoreTotal += lancers[indexLancer] + lancers[indexLancer + 1];
				indexLancer += 2;
			}
		}

		return scoreTotal;
	}

	private boolean estStrike(int index) {
		return lancers[index] == NOMBRE_QUILLES;
	}

	private boolean estSpare(int index) {
		return lancers[index] + lancers[index + 1] == NOMBRE_QUILLES;
	}

	private int bonusStrike(int index) {
		return lancers[index + 1] + lancers[index + 2];
	}

	private int bonusSpare(int index) {
		return lancers[index + 2];
	}

	/**
	 * @return vrai si la partie est terminée pour ce joueur, faux sinon
	 */
	public boolean estTerminee() {
		return terminee;
	}

	/**
	 * @return Le numéro du tour courant [1..10], ou 0 si le jeu est fini
	 */
	public int numeroTourCourant() {
		return tourCourant;
	}

	/**
	 * @return Le numéro du prochain lancer pour tour courant [1..3], ou 0 si le jeu
	 * est fini
	 */
	public int numeroProchainLancer() {
		return lancerDansLeTour;
	}
}
