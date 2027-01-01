package model;

import java.time.LocalDateTime;

public class Notification {
    private int id;
    private String message;
    private LocalDateTime dateEnvoi;
    private boolean estLue;
    private etudiant etudiant;

    public Notification(int id, String message, etudiant etudiant) {
        this.id = id; this.message = message; this.etudiant = etudiant;
        this.dateEnvoi = LocalDateTime.now(); this.estLue = false;
    }
    public int getId() { return id; }
    public String getMessage() { return message; }
    public LocalDateTime getDateEnvoi() { return dateEnvoi; }
    public boolean isEstLue() { return estLue; }
    public etudiant getEtudiant() { return etudiant; }
    public void marquerCommeLue() { estLue = true; }
    public void afficherNotification() {
        System.out.println("Notification : " + message + " | Date : " + dateEnvoi + " | Lue : " + estLue);
    }
}
