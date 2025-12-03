package champollion;

import java.util.ArrayList;
import java.util.List;

public class Enseignant extends Personne {

    private final List<ServicePrevu> servicesPrevus = new ArrayList<>();
    private final List<Intervention> interventions = new ArrayList<>();

    public Enseignant(String nom, String email) {
        super(nom, email);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant en "heures équivalent TD"
     * Pour le calcul : 1 heure de cours magistral vaut 1,5 h "équivalent TD"
     * 1 heure de TD vaut 1h "équivalent TD"
     * 1 heure de TP vaut 0,75h "équivalent TD"
     *
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     */
    public int heuresPrevues() {
        double volumeCM = 0;
        double volumeTD = 0;
        double volumeTP = 0;
        for (ServicePrevu sp : servicesPrevus) {
            volumeCM += sp.getVolumeCM();
            volumeTD += sp.getVolumeTD();
            volumeTP += sp.getVolumeTP();
        }
        double total = Math.round(volumeCM * 1.5) + Math.round(volumeTD) + Math.round(volumeTP * 0.75);
        return (int) total;
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant dans l'UE spécifiée en "heures équivalent TD"
     *
     * @param ue l'UE concernée
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     */
    public int heuresPrevuesPourUE(UE ue) {
        double volumeCM = 0;
        double volumeTD = 0;
        double volumeTP = 0;
        for (ServicePrevu sp : servicesPrevus) {
            if (sp.getUe().equals(ue)) {
                volumeCM += sp.getVolumeCM();
                volumeTD += sp.getVolumeTD();
                volumeTP += sp.getVolumeTP();
            }
        }
        double total = Math.round(volumeCM * 1.5) + Math.round(volumeTD) + Math.round(volumeTP * 0.75);
        return (int) total;
    }

    /**
     * Ajoute un enseignement au service prévu pour cet enseignant
     *
     * @param ue       l'UE concernée
     * @param volumeCM le volume d'heures de cours magistral
     * @param volumeTD le volume d'heures de TD
     * @param volumeTP le volume d'heures de TP
     */
    public void ajouteEnseignement(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        ServicePrevu sp = new ServicePrevu(ue, volumeCM, volumeTD, volumeTP);
        servicesPrevus.add(sp);
    }

    /**
     * Ajoute une intervention planifiée pour cet enseignant
     *
     * @param intervention l'intervention à ajouter
     * @throws Exception si le service prévu est dépassé
     */
    public void ajouteIntervention(Intervention intervention) throws Exception {
        if (resteAPlanifier(intervention.getMatiere(), intervention.getType()) < intervention.getDuree()) {
            throw new Exception("Le service prévu est dépassé");
        }
        interventions.add(intervention);
    }

    public List<Intervention> getInterventions() {
        return interventions;
    }

    public boolean enSousService() {
        return heuresPrevues() < 192;
    }

    public int resteAPlanifier(UE ue, TypeIntervention type) {
        int heuresPrevues = 0;
        for (ServicePrevu sp : servicesPrevus) {
            if (sp.getUe().equals(ue)) {
                switch (type) {
                    case CM:
                        heuresPrevues += sp.getVolumeCM();
                        break;
                    case TD:
                        heuresPrevues += sp.getVolumeTD();
                        break;
                    case TP:
                        heuresPrevues += sp.getVolumeTP();
                        break;
                }
            }
        }

        int heuresPlanifiees = 0;
        for (Intervention intervention : interventions) {
            if (!intervention.isAnnulee() && intervention.getMatiere().equals(ue) && intervention.getType().equals(type)) {
                heuresPlanifiees += intervention.getDuree();
            }
        }

        return heuresPrevues - heuresPlanifiees;
    }
}
