package skillplanner.models;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a study session logged by the user
 * Tracks time spent and notes for a particular skill
 */
public class StudySession implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String skillId;
    private LocalDate sessionDate;
    private double hoursSpent;
    private String notes;
    private String category;
    
    public StudySession(String skillId, LocalDate sessionDate, double hoursSpent, String notes) {
        this.id = generateId();
        this.skillId = skillId;
        this.sessionDate = sessionDate;
        this.hoursSpent = hoursSpent;
        this.notes = notes;
    }
    
    private String generateId() {
        return "SESSION_" + System.currentTimeMillis();
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public String getSkillId() {
        return skillId;
    }
    
    public void setSkillId(String skillId) {
        this.skillId = skillId;
    }
    
    public LocalDate getSessionDate() {
        return sessionDate;
    }
    
    public void setSessionDate(LocalDate sessionDate) {
        this.sessionDate = sessionDate;
    }
    
    public double getHoursSpent() {
        return hoursSpent;
    }
    
    public void setHoursSpent(double hoursSpent) {
        this.hoursSpent = hoursSpent;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public boolean isFromThisWeek() {
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusWeeks(1);
        return !sessionDate.isBefore(weekAgo) && !sessionDate.isAfter(today);
    }
    
    public boolean isFromThisMonth() {
        LocalDate today = LocalDate.now();
        return sessionDate.getYear() == today.getYear() && 
               sessionDate.getMonth() == today.getMonth();
    }
    
    @Override
    public String toString() {
        return String.format("%s - %d hours (%.1f hrs)", sessionDate, (int)hoursSpent, hoursSpent);
    }
}
