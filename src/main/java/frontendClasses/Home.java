package frontendClasses;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Named("home")
@SessionScoped
public class Home implements Serializable {
	
	private String currentPage = "tracker"; // Default-Seite

	public String getCurrentPage() {
	    return currentPage;
	}

	public void setCurrentPage(String currentPage) {
	    this.currentPage = currentPage;
	}
    // ===== Export/Import Platzhalter =====
    public void export() {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Export", "Export (Dummy)"));
    }

    public void importData() {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Import", "Import (Dummy)"));
    }

}