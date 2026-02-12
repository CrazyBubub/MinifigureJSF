package frontendClasses;

import data.Minifigure;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import logic.MinifigureService;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named("minifigureView")
@ViewScoped
public class MinifigureView implements Serializable {

    private static final long serialVersionUID = 1L;

    private final MinifigureService service = new MinifigureService();

    private List<Minifigure> minifigures = new ArrayList<>();
    private Minifigure selected;

    @PostConstruct
    public void init() {
        reload();
    }

    // --- Daten holen ---
    public void reload() {
        int userId = getUserIdOrThrow();
        minifigures = service.selectMinifiguresByUserId(userId);

        // Optional: falls selected gelöscht wurde / nicht mehr existiert
        if (selected != null) {
            Minifigure fresh = service.findByIdAndUser(selected.getId(), userId);
            selected = fresh; // kann null sein
        }
    }

    // --- "Neu" klicken ---
    public void newItem() {
        int userId = getUserIdOrThrow();

        // Neue Minifigure im Detailbereich editieren
        selected = new Minifigure();
        selected.setUserId(userId);

        // Wenn Id nicht Auto-Increment ist, musst du sie hier setzen.
        // Beispiel: selected.setId(...);
        // Da deine getHighestId Methode auskommentiert ist, lasse ich das bewusst offen.
    }

    // --- Speichern ---
    // Du hast im XHTML action="#{minifigureView.saveNewMinifigure(selected)}"
    // => Ich biete dir genau diese Signatur an.
    public void saveNewMinifigure(Minifigure m) {
        if (m == null) {
            addMsg(FacesMessage.SEVERITY_WARN, "Nichts zu speichern", "Keine Auswahl.");
            return;
        }

        int userId = getUserIdOrThrow();

        // Minimalvalidierung
        if (m.getName() == null || m.getName().trim().isEmpty()) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Name fehlt", "Bitte Name eingeben.");
            return;
        }

        // Existiert schon? -> Update, sonst Insert
        Minifigure existing = service.findByIdAndUser(m.getId(), userId);

        try {
            if (existing == null) {
                // INSERT
                service.addMinifigure(m, userId);
                addMsg(FacesMessage.SEVERITY_INFO, "Gespeichert", "Neuer Eintrag wurde angelegt.");
            } else {
                // UPDATE
                service.updateMinifigure(m);
                addMsg(FacesMessage.SEVERITY_INFO, "Aktualisiert", "Eintrag wurde aktualisiert.");
            }
        } catch (RuntimeException ex) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Fehler", ex.getMessage());
            return;
        }

        reload();
    }

    // --- Löschen (dein <p:commandButton action="#{minifigureView.delete}">) ---
    public void delete() {
        if (selected == null) {
            addMsg(FacesMessage.SEVERITY_WARN, "Nichts gelöscht", "Keine Auswahl.");
            return;
        }

        int userId = getUserIdOrThrow();

        try {
            service.deleteMinifigureByIdAndUser(selected.getId(), userId);
            addMsg(FacesMessage.SEVERITY_INFO, "Gelöscht", "Eintrag wurde gelöscht.");
            selected = null;
            reload();
        } catch (RuntimeException ex) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Fehler", ex.getMessage());
        }
    }

    // -------------------------
    // Helpers
    // -------------------------

    private int getUserIdOrThrow() {
        Object u = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getSessionMap()
                .get("user");

        if (u instanceof data.User user) {
            return user.getId(); // oder user.getUserId() je nach Model
        }
        throw new IllegalStateException("Kein User in Session (nicht eingeloggt?).");
    }

    private void addMsg(FacesMessage.Severity sev, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(sev, summary, detail));
    }

    // -------------------------
    // Getter/Setter (für JSF Binding)
    // -------------------------

    public List<Minifigure> getMinifigures() {
        return minifigures;
    }

    public void setMinifigures(List<Minifigure> minifigures) {
        this.minifigures = minifigures;
    }

    public Minifigure getSelected() {
        return selected;
    }

    public void setSelected(Minifigure selected) {
        this.selected = selected;
    }
}