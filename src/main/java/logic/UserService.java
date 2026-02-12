package logic;

import java.sql.Connection;
import util.HashUtil;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import data.User;
import database.DatabaseConnection;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class UserService {
	public User findByUsername(String username) {
	    String sql = "SELECT id, username, password FROM users WHERE username = ?";
	    try (Connection con = DatabaseConnection.open();
	         PreparedStatement ps = con.prepareStatement(sql)) {

	        ps.setString(1, username);
	        try (ResultSet rs = ps.executeQuery()) {
	            if (rs.next()) {
	                User u = new User();
	                u.setUsername(rs.getString("username"));
	                u.setPassword(rs.getString("password"));
	                return u;
	            }
	            return null;
	        }
	    } catch (SQLException e) {
	        throw new RuntimeException(e);
	    }
	}
	
	 public User findByUsernameAndPassword(String username, String password) {
		 
	        String sql = """
	            SELECT id, username, password
	            FROM users
	            WHERE username = ? AND password = ?
	        """;

	        try (Connection c = DatabaseConnection.open();
	             PreparedStatement ps = c.prepareStatement(sql)) {

	            ps.setString(1, username);
	            ps.setString(2, password);

	            ResultSet rs = ps.executeQuery();

	            if (rs.next()) {
	                return new User(
	                        rs.getInt("id"),
	                        rs.getString("username"),
	                        rs.getString("password")
	                );
	            }

	        } catch (SQLException e) {
	            throw new RuntimeException(e);
	        }

	        return null;
	    }
	 
	 public void createUser(String username, String password) {
	        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";

	        try (Connection con = DatabaseConnection.open();
	             PreparedStatement ps = con.prepareStatement(sql)) {

	            ps.setString(1, username);
	            ps.setString(2, password); // später: HASH statt Klartext
	            System.out.println(ps.executeUpdate());
	            
	            

	        } catch (SQLException e) {
	            // SQLite: UNIQUE verletzt -> User existiert schon
	        	System.out.println(e.getMessage());
	        	
	            if (e.getMessage() != null && e.getMessage().toLowerCase().contains("unique")) {
	                throw new RuntimeException("Benutzername existiert schon.");
	            }
	            throw new RuntimeException(e);
	        }
	        
	        showAllUsers();
	    }
	 
	    public void showAllUsers()
	    {
	    	String sql = "SELECT * FROM users";
	    	try (Connection con = DatabaseConnection.open();
	    			PreparedStatement ps = con.prepareStatement(sql)) {
	    		
	    		ResultSet rs = ps.executeQuery();
	    		
	    		while (rs.next()) {
	    		    System.out.println(rs.getString("username"));
	    		}
	    					
	    	}catch (SQLException e) {
	    		System.out.println(e);
	    	}
	    }
	    
	    
}
