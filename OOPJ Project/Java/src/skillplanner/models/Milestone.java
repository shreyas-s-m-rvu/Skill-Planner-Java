package skillplanner.models;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a milestone within a skill
 * Milestones help break down a skill into manageable parts
 */
public class Milestone implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String name;
    private String description;
    private MilestoneStatus status;
    private LocalDate targetDate;
    private LocalDate completedDate;
    
    public enum MilestoneStatus {
        NOT_STARTED,
        IN_PROGRESS,
        COMPLETED
    }
    
    public Milestone(String name, String description, LocalDate targetDate) {
        this.id = generateId();
        this.name = name;
        this.description = description;
        this.targetDate = targetDate;
        this.status = MilestoneStatus.NOT_STARTED;
        this.completedDate = null;
    }
    
    private String generateId() {
        return "MILESTONE_" + System.currentTimeMillis();
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public MilestoneStatus getStatus() {
        return status;
    }
    
    public void setStatus(MilestoneStatus status) {
        this.status = status;
        if (status == MilestoneStatus.COMPLETED) {
            this.completedDate = LocalDate.now();
        }
    }
    
    public LocalDate getTargetDate() {
        return targetDate;
    }
    
    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }
    
    public LocalDate getCompletedDate() {
        return completedDate;
    }
    
    public boolean isOverdue() {
        if (status != MilestoneStatus.COMPLETED && targetDate != null) {
            return LocalDate.now().isAfter(targetDate);
        }
        return false;
    }
    
    public int getProgressPercentage() {
        return status == MilestoneStatus.COMPLETED ? 100 : 0;
    }
    
    @Override
    public String toString() {
        return name + " [" + status + "]";
    }
}
