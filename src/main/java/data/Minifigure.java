package data;

/**
 * This class represents one minifigure.
 * It contains properties like the ID, Name, Description, ThemeIdx and ConditionIdx
 */
public class Minifigure {
    private int Id;
    private String Name;
    private String Description;
    private int ThemeIdx;
    private int ConditionIdx;
    private int UserId;

    /**
     * Constructor to initialize a new minifigure.
     * @param id The unique identifier of the minifigure.
     * @param name The name of the minifigure.
     * @param description The description of the minifigure.
     * @param theme The specified theme of the minifigure e.g. Harry Potter or Star Wars.
     * @param condition The condition of the minifigure e.g. new or used.
     */
    public Minifigure(int id, String name, String description, int theme, int condition, int userId)
    {
        Id = id;
        Name = name;
        Description = description;
        ThemeIdx = theme;
        ConditionIdx = condition;
        UserId = userId;

    }
    
    public Minifigure()
    {
    	
    }
    
    public Minifigure(String name, String description, int theme, int condition, int userId)
    {
        Name = name;
        Description = description;
        ThemeIdx = theme;
        ConditionIdx = condition;
        UserId = userId;

    }
    
    

    public int getUserId() { return UserId; }
    public void setUserId(int userId) { this.UserId = userId; }

    public int getId()
    {
        return Id;
    }

    public String getName()
    {
        return Name;
    }

    public void setName(String name)
    {
        Name = name;
    }

    public String getDescription() {
        return Description;
    }

    public void setDescription(String description) {
        Description = description;
    }

    public int getTheme()
    {
        return ThemeIdx;
    }

    public void setTheme(int theme)
    {
        ThemeIdx = theme;
    }
    public int getCondition()
    {
        return ConditionIdx;
    }

    public void setCondition(int condition) {
        ConditionIdx = condition;
    }
}
