package skillplanner.models;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Represents a skill that a user wants to learn
 * Contains milestones and study sessions for tracking progress
 */
public class Skill implements Serializable, Comparable<Skill> {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String name;
    private String category;
    private String description;
    private Priority priority;
    private LocalDate createdDate;
    private LocalDate targetCompletionDate;
    private boolean archived;
    private List<Milestone> milestones;
    private List<StudySession> studySessions;
    
    public Skill(String name, String category, LocalDate targetDate, Priority priority) {
        this.id = generateId();
        this.name = name;
        this.category = category;
        this.targetCompletionDate = targetDate;
        this.priority = priority;
        this.createdDate = LocalDate.now();
        this.archived = false;
        this.milestones = new ArrayList<>();
        this.studySessions = new ArrayList<>();
    }
    
    private String generateId() {
        return "SKILL_" + System.currentTimeMillis();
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
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Priority getPriority() {
        return priority;
    }
    
    public void setPriority(Priority priority) {
        this.priority = priority;
    }
    
    public LocalDate getCreatedDate() {
        return createdDate;
    }
    
    public LocalDate getTargetCompletionDate() {
        return targetCompletionDate;
    }
    
    public void setTargetCompletionDate(LocalDate date) {
        this.targetCompletionDate = date;
    }
    
    public boolean isArchived() {
        return archived;
    }
    
    public void setArchived(boolean archived) {
        this.archived = archived;
    }
    
    public List<Milestone> getMilestones() {
        return new ArrayList<>(milestones);
    }
    
    public void addMilestone(Milestone milestone) {
        milestones.add(milestone);
    }
    
    public void removeMilestone(String milestoneId) {
        milestones.removeIf(m -> m.getId().equals(milestoneId));
    }
    
    public List<StudySession> getStudySessions() {
        return new ArrayList<>(studySessions);
    }
    
    public void addStudySession(StudySession session) {
        session.setSkillId(this.id);
        studySessions.add(session);
    }
    
    public void removeStudySession(String sessionId) {
        studySessions.removeIf(s -> s.getId().equals(sessionId));
    }
    
    // Progress and Statistics
    public int getCompletionPercentage() {
        if (milestones.isEmpty()) {
            return 0;
        }
        long completedCount = milestones.stream()
            .filter(m -> m.getStatus() == Milestone.MilestoneStatus.COMPLETED)
            .count();
        return (int) ((completedCount * 100) / milestones.size());
    }
    
    public double getTotalHoursSpent() {
        return studySessions.stream()
            .mapToDouble(StudySession::getHoursSpent)
            .sum();
    }
    
    public double getWeeklyHours() {
        return studySessions.stream()
            .filter(StudySession::isFromThisWeek)
            .mapToDouble(StudySession::getHoursSpent)
            .sum();
    }
    
    public double getMonthlyHours() {
        return studySessions.stream()
            .filter(StudySession::isFromThisMonth)
            .mapToDouble(StudySession::getHoursSpent)
            .sum();
    }
    
    public List<StudySession> getSessionsFromThisWeek() {
        return studySessions.stream()
            .filter(StudySession::isFromThisWeek)
            .collect(Collectors.toList());
    }
    
    public List<StudySession> getSessionsFromThisMonth() {
        return studySessions.stream()
            .filter(StudySession::isFromThisMonth)
            .collect(Collectors.toList());
    }
    
    public int getCompletedMilestonesCount() {
        return (int) milestones.stream()
            .filter(m -> m.getStatus() == Milestone.MilestoneStatus.COMPLETED)
            .count();
    }
    
    public int getTotalMilestonesCount() {
        return milestones.size();
    }
    
    public boolean isLaggingBehind() {
        if (targetCompletionDate == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        if (today.isAfter(targetCompletionDate)) {
            return getCompletionPercentage() < 100;
        }
        return false;
    }
    
    public boolean isDueWithinDays(int days) {
        if (targetCompletionDate == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        LocalDate checkDate = today.plusDays(days);
        return !targetCompletionDate.isBefore(today) && 
               !targetCompletionDate.isAfter(checkDate);
    }
    
    @Override
    public int compareTo(Skill other) {
        // Compare by priority first (high to low)
        if (this.priority.getLevel() != other.priority.getLevel()) {
            return Integer.compare(other.priority.getLevel(), this.priority.getLevel());
        }
        // Then by completion percentage (lower to higher)
        return Integer.compare(this.getCompletionPercentage(), other.getCompletionPercentage());
    }
    
    @Override
    public String toString() {
        return String.format("%s [%s] - %d%% complete", name, category, getCompletionPercentage());
    }
}
