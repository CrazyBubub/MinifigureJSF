package frontendClasses;

import java.io.IOException;
import java.io.Serializable;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

import logic.UserService;
import data.User;
import util.HashUtil;

@Named("login")
@SessionScoped
public class Login implements Serializable {

    private String username;
    private String password;

    private final UserService userService = new UserService();

    /*
     * =========================
     * LOGIN
     * =========================
     */
    public String login() {

        FacesContext fc = FacesContext.getCurrentInstance();

        User userByName = userService.findByUsername(username.trim());
        if (userByName == null) {
            fc.addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Login fehlgeschlagen", "Benutzername existiert nicht."));
            return null;
        }

        String hashed = HashUtil.sha256(password);
        User user = userService.findByUsernameAndPassword(username.trim(), hashed);

        if (user == null) {
            fc.addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Login fehlgeschlagen", "Falsche Daten"));
            return null;
        }

        /*
         * ⭐ WICHTIG:
         * Login wird NUR über Session gespeichert
         */
        fc.getExternalContext().getSessionMap().put("user", user);

        return "/home.xhtml?faces-redirect=true";
    }


    /*
     * =========================
     * LOGOUT
     * =========================
     */
    public void logout() throws IOException {

        FacesContext fc = FacesContext.getCurrentInstance();
        String ctx = fc.getExternalContext().getRequestContextPath();

        fc.getExternalContext().invalidateSession();   // Session komplett löschen
        fc.getExternalContext().redirect(ctx + "/index.xhtml");
        fc.responseComplete();
    }


    /*
     * =========================
     * PAGE PROTECTION
     * =========================
     */
    public void requireLogin() throws IOException {

        FacesContext fc = FacesContext.getCurrentInstance();

        if (!isLoggedIn()) {
            fc.getExternalContext().redirect(
                fc.getExternalContext().getRequestContextPath() + "/index.xhtml"
            );
            fc.responseComplete();
        }
    }


    /*
     * =========================
     * LOGIN STATE
     * =========================
     */
    public boolean isLoggedIn() {
        FacesContext fc = FacesContext.getCurrentInstance();
        return fc.getExternalContext().getSessionMap().get("user") != null;
    }


    /*
     * =========================
     * REGISTER
     * =========================
     */
    public void register() {
        try {
            String hashed = HashUtil.sha256(password);
            userService.createUser(username.trim(), hashed);

            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Registrierung ok", "User wurde angelegt. Du kannst dich jetzt anmelden."));
        }
        catch (RuntimeException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Registrierung fehlgeschlagen", e.getMessage()));
        }
    }


    /*
     * =========================
     * GETTER / SETTER
     * =========================
     */
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}