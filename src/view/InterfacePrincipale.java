package view;

import dao.DemandeDAO;
import fichiers.GestionFichiers;
import java.io.IOException;
import dao.UtilisateurDAO;
import database.InitialisationBD;
import exceptions.DemandeIntrouvableException;
import gestion.gestiondemandes;
import gestion.gestionutilisateur;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.*;

import java.sql.SQLException;
import java.util.List;

public class InterfacePrincipale extends Application {
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final DemandeDAO demandeDAO = new DemandeDAO();
    // Les gestionnaires génériques/collections du projet sont conservés.
    private final gestionutilisateur gestionUtilisateurs = new gestionutilisateur();
    private final gestiondemandes gestionDemandes = new gestiondemandes();

    @Override
    public void start(Stage stage) {
        try {
            InitialisationBD.initialiser();
            afficherConnexion(stage);
        } catch (SQLException ex) {
            afficherErreur("Connexion MySQL impossible",
                "Vérifiez MySQL, la base et les paramètres dans README.md.\n" + ex.getMessage());
        }
    }

    private void afficherConnexion(Stage stage) {
        Label titre = new Label("Gestion des Services Universitaires");
        titre.setStyle("-fx-font-size: 21px; -fx-font-weight: bold;");
        TextField email = new TextField();
        email.setPromptText("Adresse email");
        email.setMaxWidth(300);
        PasswordField mdp = new PasswordField();
        mdp.setPromptText("Mot de passe");
        mdp.setMaxWidth(300);

        Button connexion = new Button("Se connecter");
        Button inscription = new Button("Créer un compte étudiant");
        connexion.setDefaultButton(true);

        connexion.setOnAction(e -> {
            if (email.getText().isBlank() || mdp.getText().isBlank()) {
                afficherErreur("Champs obligatoires", "Saisissez votre email et votre mot de passe.");
                return;
            }
            try {
                utilisateur u = utilisateurDAO.authentifier(email.getText(), mdp.getText());
                if (u == null) {
                    afficherErreur("Connexion refusée", "Email ou mot de passe incorrect.");
                } else if (u instanceof etudiant etu) {
                    etu.seConnecter();
                    afficherEspaceEtudiant(stage, etu);
                } else if (u instanceof administrateur admin) {
                    admin.seConnecter();
                    afficherEspaceAdministrateur(stage, admin);
                }
            } catch (SQLException ex) {
                afficherErreur("Erreur JDBC", ex.getMessage());
            }
        });
        inscription.setOnAction(e -> afficherInscription(stage));

        VBox root = new VBox(14, titre, new Label("Connectez-vous à votre espace"),
            email, mdp, connexion, inscription);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f4f6f9;");
        stage.setTitle("Connexion - Services universitaires");
        stage.setScene(new Scene(root, 600, 420));
        stage.show();
    }

    private void afficherInscription(Stage stage) {
        TextField nom = new TextField(); nom.setPromptText("Nom");
        TextField prenom = new TextField(); prenom.setPromptText("Prénom");
        TextField email = new TextField(); email.setPromptText("Email");
        PasswordField mdp = new PasswordField(); mdp.setPromptText("Mot de passe");
        TextField numero = new TextField(); numero.setPromptText("Numéro étudiant");
        TextField filiere = new TextField(); filiere.setPromptText("Filière");
        TextField niveau = new TextField(); niveau.setPromptText("Niveau");

        Button creer = new Button("Créer mon compte");
        Button retour = new Button("Retour à la connexion");
        creer.setOnAction(e -> {
            if (nom.getText().isBlank() || prenom.getText().isBlank()
                || email.getText().isBlank() || mdp.getText().isBlank()
                || numero.getText().isBlank() || filiere.getText().isBlank()
                || niveau.getText().isBlank()) {
                afficherErreur("Champs obligatoires", "Remplissez tous les champs.");
                return;
            }
            try {
                int num = Integer.parseInt(numero.getText().trim());
                etudiant etu = new etudiant(0, nom.getText().trim(), prenom.getText().trim(),
                    email.getText().trim(), mdp.getText(), num, filiere.getText().trim(), niveau.getText().trim());
                utilisateurDAO.inscrireEtudiant(etu);
                afficherInformation("Inscription réussie", "Votre compte étudiant a été créé. Vous pouvez vous connecter.");
                afficherConnexion(stage);
            } catch (NumberFormatException ex) {
                afficherErreur("Numéro invalide", "Le numéro étudiant doit être un entier.");
            } catch (SQLException ex) {
                afficherErreur("Inscription impossible", "Vérifiez l'email (unique) et le numéro étudiant.\n" + ex.getMessage());
            }
        });
        retour.setOnAction(e -> afficherConnexion(stage));
        VBox root = new VBox(9, new Label("Inscription étudiant"), nom, prenom, email, mdp, numero, filiere, niveau, creer, retour);
        root.setPadding(new Insets(20)); root.setAlignment(Pos.CENTER);
        root.setMaxWidth(380);
        stage.setScene(new Scene(new StackPane(root), 600, 560));
        stage.setTitle("Inscription étudiant");
    }

    private void afficherEspaceEtudiant(Stage stage, etudiant etu) {
        Label titre = new Label("Bienvenue " + etu.getPrenom() + " " + etu.getNom());
        titre.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        TextField champTitre = new TextField(); champTitre.setPromptText("Titre de la demande");
        TextArea description = new TextArea(); description.setPromptText("Décrivez votre demande"); description.setPrefRowCount(4);
        ComboBox<typedeDemande> type = new ComboBox<>();
        type.setPromptText("Type de demande"); type.setMaxWidth(Double.MAX_VALUE);

        try { type.setItems(FXCollections.observableArrayList(demandeDAO.listerTypes())); }
        catch (SQLException ex) { afficherErreur("Erreur", ex.getMessage()); }

        Button envoyer = new Button("Envoyer la demande");
        Button mesDemandes = new Button("Mes demandes");
        Button notifications = new Button("Mes notifications");
        Button deconnexion = new Button("Déconnexion");

        envoyer.setOnAction(e -> {
            if (champTitre.getText().isBlank() || description.getText().isBlank() || type.getValue() == null) {
                afficherErreur("Champs obligatoires", "Saisissez un titre, une description et un type.");
                return;
            }
            try {
                Demande d = new Demande(0, champTitre.getText().trim(), description.getText().trim(), etu, type.getValue());
                demandeDAO.ajouter(d);
                gestionDemandes.ajouterDemande(d);
                afficherInformation("Demande envoyée", "Votre demande a été enregistrée.");
                champTitre.clear(); description.clear(); type.setValue(null);
            } catch (SQLException ex) { afficherErreur("Erreur d'enregistrement", ex.getMessage()); }
        });
        mesDemandes.setOnAction(e -> afficherDemandesEtudiant(stage, etu));
        notifications.setOnAction(e -> afficherNotifications(stage, etu));
        deconnexion.setOnAction(e -> { etu.seDeconnecter(); afficherConnexion(stage); });

        VBox root = new VBox(13, titre, new Separator(), new Label("Nouvelle demande"),
            champTitre, description, type, envoyer, new Separator(), mesDemandes, notifications, deconnexion);
        root.setPadding(new Insets(25)); root.setAlignment(Pos.CENTER); root.setMaxWidth(520);
        stage.setScene(new Scene(new StackPane(root), 700, 620));
        stage.setTitle("Espace étudiant");
    }

    private void afficherDemandesEtudiant(Stage stage, etudiant etu) {
        TableView<Demande> table = creerTableDemandes(false);
        ObservableList<Demande> liste = FXCollections.observableArrayList();
        try { liste.setAll(demandeDAO.listerParEtudiant(etu.getId())); }
        catch (SQLException ex) { afficherErreur("Erreur", ex.getMessage()); }
        table.setItems(liste);
        Button historique = new Button("Voir l'historique de la demande sélectionnée");
        historique.setOnAction(e -> {
            Demande d = table.getSelectionModel().getSelectedItem();
            if (d == null) { afficherErreur("Sélection", "Sélectionnez une demande."); return; }
            afficherHistorique(d.getId());
        });
        Button retour = new Button("Retour");
        retour.setOnAction(e -> afficherEspaceEtudiant(stage, etu));
        VBox root = new VBox(12, new Label("Mes demandes"), table, historique, retour);
        root.setPadding(new Insets(18));
        stage.setScene(new Scene(root, 900, 520));
        stage.setTitle("Mes demandes");
    }

    private void afficherEspaceAdministrateur(Stage stage, administrateur admin) {
        TableView<Demande> table = creerTableDemandes(true);
        ObservableList<Demande> liste = FXCollections.observableArrayList();
        chargerToutesDemandes(liste);
        table.setItems(liste);

        ComboBox<StatutDemande> statut = new ComboBox<>();
        statut.getItems().addAll(
            new StatutDemande(1, "En attente"),
            new StatutDemande(2, "En cours"),
            new StatutDemande(3, "Acceptée"),
            new StatutDemande(4, "Refusée")
        );
        statut.setPromptText("Nouveau statut");
        TextArea commentaire = new TextArea();
        commentaire.setPromptText("Commentaire destiné à l'étudiant");
        commentaire.setPrefRowCount(2);

        Button traiter = new Button("Traiter la demande");
        traiter.setOnAction(e -> {
            Demande d = table.getSelectionModel().getSelectedItem();
            if (d == null || statut.getValue() == null || commentaire.getText().isBlank()) {
                afficherErreur("Informations manquantes", "Sélectionnez une demande, un statut et saisissez un commentaire.");
                return;
            }
            try {
                demandeDAO.traiter(d.getId(), statut.getValue(), commentaire.getText().trim(), admin);
                afficherInformation("Traitement enregistré", "Le statut, l'historique et la notification ont été enregistrés.");
                commentaire.clear(); statut.setValue(null);
                chargerToutesDemandes(liste);
            } catch (SQLException ex) {
                afficherErreur("Traitement impossible", ex.getMessage());
            }
        });
        Button historique = new Button("Historique");
        historique.setOnAction(e -> {
            Demande d = table.getSelectionModel().getSelectedItem();
            if (d == null) { afficherErreur("Sélection", "Sélectionnez une demande."); return; }
            afficherHistorique(d.getId());
        });
        Button actualiser = new Button("Actualiser");
        actualiser.setOnAction(e -> chargerToutesDemandes(liste));
        
        Button exporter = new Button("Exporter les demandes");

        exporter.setOnAction(e -> {
            try {
                // Récupérer toutes les demandes depuis MySQL
                List<Demande> demandes = demandeDAO.listerToutes();

                // Créer l'objet GestionFichiers
                GestionFichiers gestionFichiers =
                    new GestionFichiers("GestionServicesUniversitaires/exports/demandes.csv");

                // Exporter les demandes
                gestionFichiers.exporterDemandes(demandes);

                afficherInformation(
                    "Export réussi",
                    "Les demandes ont été exportées dans exports/demandes.csv"
                );

            } catch (SQLException | IOException ex) {
                afficherErreur("Erreur d'export", ex.getMessage());
            }
        });
        
        Button deconnexion = new Button("Déconnexion");
        deconnexion.setOnAction(e -> { admin.seDeconnecter(); afficherConnexion(stage); });

        HBox traitement = new HBox(10, statut, traiter);
        VBox root = new VBox(12,
        	    new Label("Espace administrateur — toutes les demandes"),
        	    table,
        	    new Label("Traitement de la demande sélectionnée"),
        	    traitement,
        	    commentaire,
        	    new HBox(10, historique, actualiser, exporter, deconnexion)
        	);
        root.setPadding(new Insets(18));
        stage.setScene(new Scene(root, 1050, 680));
        stage.setTitle("Espace administrateur");
    }

    private TableView<Demande> creerTableDemandes(boolean afficherEtudiant) {
        TableView<Demande> table = new TableView<>();
        TableColumn<Demande, Number> id = new TableColumn<>("ID");
        id.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()));
        TableColumn<Demande, String> titre = new TableColumn<>("Titre");
        titre.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTitre()));
        TableColumn<Demande, String> description = new TableColumn<>("Description");
        description.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDescription()));
        TableColumn<Demande, String> type = new TableColumn<>("Type");
        type.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTypeDemande().getNom()));
        TableColumn<Demande, String> statut = new TableColumn<>("Statut");
        statut.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStatut().getLibelle()));
        table.getColumns().add(id); table.getColumns().add(titre); table.getColumns().add(description);
        if (afficherEtudiant) {
            TableColumn<Demande, String> etudiantCol = new TableColumn<>("Étudiant");
            etudiantCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getEtudiant().getNom() + " " + c.getValue().getEtudiant().getPrenom()));
            table.getColumns().add(etudiantCol);
        }
        table.getColumns().add(type); table.getColumns().add(statut);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return table;
    }

    private void chargerToutesDemandes(ObservableList<Demande> liste) {
        try { liste.setAll(demandeDAO.listerToutes()); }
        catch (SQLException ex) { afficherErreur("Erreur de chargement", ex.getMessage()); }
    }

    private void afficherHistorique(int demandeId) {
        try {
            List<MiseAJour> historiques = demandeDAO.historique(demandeId);
            StringBuilder texte = new StringBuilder();
            if (historiques.isEmpty()) texte.append("Aucune mise à jour pour cette demande.");
            for (MiseAJour m : historiques) {
                texte.append(m.getDateMiseAJour()).append("\n")
                    .append(m.getAncienStatut()).append(" → ").append(m.getNouveauStatut()).append("\n")
                    .append(m.getContenu()).append("\nAdministrateur : ")
                    .append(m.getAdministrateur().getNom()).append("\n\n");
            }
            afficherInformation("Historique de la demande #" + demandeId, texte.toString());
        } catch (SQLException ex) { afficherErreur("Erreur historique", ex.getMessage()); }
    }

    private void afficherNotifications(Stage stage, etudiant etu) {
        try {
            List<Notification> notifications = demandeDAO.notifications(etu.getId());
            ListView<String> liste = new ListView<>();
            for (Notification n : notifications) {
                liste.getItems().add((n.isEstLue() ? "LUE — " : "NON LUE — ") + n.getMessage());
            }
            Button marquerLue = new Button("Marquer la notification sélectionnée comme lue");
            marquerLue.setOnAction(e -> {
                int index = liste.getSelectionModel().getSelectedIndex();
                if (index < 0) { afficherErreur("Sélection", "Sélectionnez une notification."); return; }
                try {
                    demandeDAO.marquerNotificationLue(notifications.get(index).getId());
                    afficherNotifications(stage, etu);
                } catch (SQLException ex) { afficherErreur("Erreur", ex.getMessage()); }
            });
            Button retour = new Button("Retour");
            retour.setOnAction(e -> afficherEspaceEtudiant(stage, etu));
            VBox root = new VBox(12, new Label("Mes notifications"), liste, marquerLue, retour);
            root.setPadding(new Insets(18));
            stage.setScene(new Scene(root, 700, 480));
            stage.setTitle("Notifications");
        } catch (SQLException ex) { afficherErreur("Erreur notifications", ex.getMessage()); }
    }

    private void afficherInformation(String titre, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(titre); a.setHeaderText(null); a.setContentText(message); a.showAndWait();
    }
    private void afficherErreur(String titre, String message) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(titre); a.setHeaderText(null); a.setContentText(message); a.showAndWait();
    }
}
