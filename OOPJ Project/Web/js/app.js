// ============ Data Management ============
const STORAGE_KEY = 'skillPlannerData';

// Skills Data Structure
let skillsData = [];
let currentSkillId = null;
let charts = {};

// Initialize app
document.addEventListener('DOMContentLoaded', async () => {
    setDefaultDates();
    await loadSkillsData();
    updateDashboard();
});

// Load skills from backend API or localStorage
async function loadSkillsData() {
    try {
        skillsData = await apiClient.fetchAllSkills();
        if (!Array.isArray(skillsData) || skillsData.length === 0) {
            console.log('No skills from API, loading demo data...');
            loadDemoData();
        }
    } catch (error) {
        console.error('Failed to load skills:', error);
        skillsData = loadData(); // Fallback to localStorage
        if (skillsData.length === 0) {
            loadDemoData();
        }
    }
}

// Set default dates in forms
function setDefaultDates() {
    const today = new Date().toISOString().split('T')[0];
    document.getElementById('skillTarget').value = today;
    document.getElementById('sessionDate').value = today;

    // Set default target date to 6 months from now
    const sixMonthsLater = new Date();
    sixMonthsLater.setMonth(sixMonthsLater.getMonth() + 6);
    document.getElementById('skillTarget').value = sixMonthsLater.toISOString().split('T')[0];

    // Set session date to today
    document.getElementById('sessionDate').value = today;
}

// ============ Navigation ============
function showDashboard() {
    showSection('dashboard');
    updateDashboard();
    updateNavbar('Dashboard');
}

function showAddSkill() {
    showSection('addSkillSection');
    updateNavbar('Add Skill');
    document.getElementById('addSkillForm').reset();
}

function showReports() {
    showSection('reportsSection');
    updateNavbar('Reports');
    setTimeout(updateReports, 100);
}

function showSettings() {
    showSection('settingsSection');
    updateNavbar('Settings');
}

function showSection(sectionId) {
    // Hide all sections
    const sections = document.querySelectorAll('.section');
    sections.forEach(s => s.classList.remove('active'));

    // Show selected section
    document.getElementById(sectionId).classList.add('active');

    // Scroll to top
    window.scrollTo(0, 0);
}

function updateNavbar(label) {
    const navLinks = document.querySelectorAll('.navbar-menu a');
    navLinks.forEach(link => link.classList.remove('active'));

    // Match current section and update navbar
    const menuMap = {
        'dashboard': 0,
        'addSkillSection': 1,
        'reportsSection': 2,
        'settingsSection': 3
    };

    const sectionId = Object.keys(menuMap).find(key => {
        return document.getElementById(key).classList.contains('active');
    });

    if (sectionId && menuMap[sectionId] !== undefined) {
        navLinks[menuMap[sectionId]].classList.add('active');
    }
}

// ============ Dashboard Functions ============
function updateDashboard() {
    updateStats();
    renderSkillCards();
    updateAlerts();
}

function updateStats() {
    const activeSkills = skillsData.filter(s => !s.archived).length;
    const totalHours = skillsData.reduce((sum, skill) => sum + getTotalHours(skill), 0);
    const weeklyHours = skillsData.reduce((sum, skill) => sum + getWeeklyHours(skill), 0);
    const avgCompletion = skillsData.length > 0 
        ? Math.round(skillsData.reduce((sum, skill) => sum + skill.completion, 0) / skillsData.length)
        : 0;

    document.getElementById('activeSkillsCount').textContent = activeSkills;
    document.getElementById('weeklyHours').textContent = weeklyHours.toFixed(1);
    document.getElementById('totalHours').textContent = totalHours.toFixed(1);
    document.getElementById('avgCompletion').textContent = avgCompletion + '%';
}

function renderSkillCards() {
    const container = document.getElementById('skillsGrid');
    const activeSkills = skillsData.filter(s => !s.archived);

    if (activeSkills.length === 0) {
        container.innerHTML = `
            <div class="empty-state" style="grid-column: 1/-1;">
                <i class="fas fa-lightbulb"></i>
                <h3>No skills yet</h3>
                <p>Get started by creating your first skill</p>
            </div>
        `;
        return;
    }

    container.innerHTML = activeSkills.map(skill => `
        <div class="skill-card" onclick="viewSkillDetails('${skill.id}')">
            <div class="skill-header">
                <div class="skill-name">${skill.name}</div>
                <span class="skill-priority priority-${skill.priority.toLowerCase()}">
                    ${skill.priority}
                </span>
            </div>
            <div class="skill-category">📚 ${skill.category}</div>

            <div class="skill-progress">
                <div class="progress-label">
                    <span>Progress</span>
                    <span>${skill.completion}%</span>
                </div>
                <div class="progress-bar">
                    <div class="progress-fill" style="width: ${skill.completion}%"></div>
                </div>
            </div>

            <div class="skill-stats">
                <div class="skill-stat">
                    <div class="skill-stat-label">Hours</div>
                    <div class="skill-stat-value">${getTotalHours(skill).toFixed(1)}</div>
                </div>
                <div class="skill-stat">
                    <div class="skill-stat-label">Milestones</div>
                    <div class="skill-stat-value">${skill.milestones.filter(m => m.status === 'COMPLETED').length}/${skill.milestones.length}</div>
                </div>
            </div>

            <div class="skill-milestones">
                ${skill.milestones.slice(0, 3).map(m => `
                    <div class="milestone ${m.status === 'COMPLETED' ? 'completed' : ''}">
                        <span class="milestone-check" style="border-color: ${m.status === 'COMPLETED' ? 'var(--success-color)' : 'var(--gray-border)'}">
                            ${m.status === 'COMPLETED' ? '✓' : ''}
                        </span>
                        <span>${m.name}</span>
                    </div>
                `).join('')}
            </div>

            <div class="skill-actions">
                <button class="btn-small primary" onclick="event.stopPropagation(); openSessionModal('${skill.id}')">
                    <i class="fas fa-plus"></i> Log
                </button>
                <button class="btn-small secondary" onclick="event.stopPropagation(); openSkillModal('${skill.id}')">
                    <i class="fas fa-edit"></i> Edit
                </button>
            </div>
        </div>
    `).join('');
}

function updateAlerts() {
    const container = document.getElementById('alertsContainer');
    const alerts = [];

    // Check for lagging skills
    skillsData.forEach(skill => {
        if (!skill.archived && skill.targetDate) {
            const target = new Date(skill.targetDate);
            const today = new Date();
            if (today > target && skill.completion < 100) {
                alerts.push({
                    type: 'danger',
                    icon: 'fa-exclamation-circle',
                    title: 'Deadline Passed',
                    message: `"${skill.name}" missed its deadline`
                });
            }
        }
    });

    // Check for due soon
    skillsData.forEach(skill => {
        if (!skill.archived && skill.targetDate) {
            const target = new Date(skill.targetDate);
            const today = new Date();
            const daysLeft = Math.ceil((target - today) / (1000 * 60 * 60 * 24));
            if (daysLeft > 0 && daysLeft <= 7 && skill.completion < 100) {
                alerts.push({
                    type: 'warning',
                    icon: 'fa-clock',
                    title: 'Deadline Approaching',
                    message: `"${skill.name}" is due in ${daysLeft} days`
                });
            }
        }
    });

    // Check for no activity
    if (getWeeklyHours() === 0) {
        alerts.push({
            type: 'warning',
            icon: 'fa-calendar',
            title: 'No Activity This Week',
            message: 'Log a study session to keep up with your goals'
        });
    }

    // Show encouragement if doing well
    if (skillsData.length > 0) {
        const avgCompletion = skillsData.reduce((sum, skill) => sum + skill.completion, 0) / skillsData.length;
        if (avgCompletion > 50 && alerts.length === 0) {
            alerts.push({
                type: 'success',
                icon: 'fa-star',
                title: 'Great Progress',
                message: 'You are doing amazing! Keep up the good work'
            });
        }
    }

    if (alerts.length === 0) {
        container.innerHTML = '<p style="color: var(--gray-text); text-align: center;">All systems go! No alerts at the moment.</p>';
        return;
    }

    container.innerHTML = alerts.map(alert => `
        <div class="alert ${alert.type}">
            <i class="fas ${alert.icon} alert-icon"></i>
            <div class="alert-content">
                <div class="alert-title">${alert.title}</div>
                <div class="alert-message">${alert.message}</div>
            </div>
        </div>
    `).join('');
}

// ============ Skill Management ============
async function addSkill(event) {
    event.preventDefault();

    const name = document.getElementById('skillName').value;
    const category = document.getElementById('skillCategory').value;
    const priority = document.getElementById('skillPriority').value;
    const targetDate = document.getElementById('skillTarget').value;
    const description = document.getElementById('skillDescription').value;

    try {
        const newSkill = await apiClient.createSkill({
            name: name,
            category: category,
            priority: priority,
            targetDate: targetDate,
            description: description,
            milestones: []
        });

        skillsData.push(newSkill);
        saveData(skillsData);
        showDashboard();
        alert('Skill created successfully!');
    } catch (error) {
        alert('Failed to create skill: ' + error.message);
    }
}

function addMilestoneInput() {
    const container = document.getElementById('milestonesContainer');
    const input = document.createElement('div');
    input.className = 'milestone-input';
    input.innerHTML = `
        <input type="text" placeholder="Milestone name" class="milestone-name">
        <input type="date" class="milestone-date">
        <button type="button" onclick="removeMilestone(this)" class="btn-small">
            <i class="fas fa-trash"></i>
        </button>
    `;
    container.appendChild(input);
}

function removeMilestone(button) {
    button.parentElement.remove();
}

function viewSkillDetails(skillId) {
    const skill = skillsData.find(s => s.id === skillId);
    currentSkillId = skillId;
    
    const completedMilestones = skill.milestones.filter(m => m.status === 'COMPLETED').length;
    
    const content = `
        <div style="padding: 1rem;">
            <h2>${skill.name}</h2>
            <div style="margin: 1.5rem 0;">
                <span class="skill-priority priority-${skill.priority.toLowerCase()}">${skill.priority}</span>
                <p style="color: var(--gray-text); margin-top: 0.5rem;">
                    📚 ${skill.category} • Target: ${formatDate(skill.targetDate)}
                </p>
            </div>

            <div style="background: var(--light-bg); padding: 1rem; border-radius: var(--radius-md); margin-bottom: 1.5rem;">
                <div style="display: flex; justify-content: space-between; margin-bottom: 0.5rem;">
                    <span>Overall Progress</span>
                    <span>${skill.completion}%</span>
                </div>
                <div class="progress-bar">
                    <div class="progress-fill" style="width: ${skill.completion}%"></div>
                </div>
            </div>

            <div style="display: flex; justify-content: space-between; align-items: center; margin: 1.5rem 0 1rem 0;">
                <h3 style="margin: 0;">Milestones (${completedMilestones}/${skill.milestones.length})</h3>
                <button class="btn-small primary" onclick="openAddMilestoneModal('${skillId}')" style="padding: 0.4rem 0.8rem; font-size: 0.8rem;">
                    <i class="fas fa-plus"></i> Add Milestone
                </button>
            </div>
            <div style="max-height: 300px; overflow-y: auto;">
                ${skill.milestones.map(m => `
                    <div style="display: flex; align-items: center; gap: 0.5rem; padding: 0.75rem; margin-bottom: 0.5rem; background: var(--light-bg); border-radius: var(--radius-sm);">
                        <input type="checkbox" ${m.status === 'COMPLETED' ? 'checked' : ''} style="cursor: pointer;" onchange="toggleMilestone('${skillId}', '${m.id}')">
                        <div style="flex: 1; cursor: pointer;" onclick="toggleMilestone('${skillId}', '${m.id}')">
                            <span>${m.name}</span>
                            <span style="color: var(--gray-text); font-size: 0.85rem; display: block; margin-top: 0.2rem;">${formatDate(m.targetDate)}</span>
                        </div>
                        <button class="btn-small secondary" onclick="openEditMilestoneModal('${skillId}', '${m.id}')" style="padding: 0.3rem 0.6rem; font-size: 0.75rem;">
                            <i class="fas fa-edit"></i>
                        </button>
                        <button class="btn-small secondary" onclick="deleteMilestone('${skillId}', '${m.id}')" style="padding: 0.3rem 0.6rem; font-size: 0.75rem; background: #fee2e2; color: var(--danger-color); border-color: var(--danger-color);">
                            <i class="fas fa-trash"></i>
                        </button>
                    </div>
                `).join('')}
            </div>

            <h3 style="margin: 1.5rem 0 1rem 0;">Study Sessions (${skill.sessions.length})</h3>
            <div style="max-height: 200px; overflow-y: auto;">
                ${skill.sessions.slice().reverse().map(s => `
                    <div style="padding: 0.75rem; margin-bottom: 0.5rem; background: var(--light-bg); border-radius: var(--radius-sm); border-left: 3px solid var(--primary-color);">
                        <div style="display: flex; justify-content: space-between;">
                            <strong>${formatDate(s.date)}</strong>
                            <span>${s.hours} hours</span>
                        </div>
                        ${s.notes ? `<p style="color: var(--gray-text); margin-top: 0.5rem; font-size: 0.9rem;">${s.notes}</p>` : ''}
                    </div>
                `).join('')}
            </div>

            <div style="display: flex; gap: 0.5rem; margin-top: 1.5rem;">
                <button class="btn btn-primary" onclick="openSessionModal('${skillId}')">
                    <i class="fas fa-plus"></i> Log Session
                </button>
                <button class="btn btn-danger" onclick="deleteSkill('${skillId}')">
                    <i class="fas fa-trash"></i> Delete
                </button>
            </div>
        </div>
    `;

    document.getElementById('skillModalContent').innerHTML = content;
    openSkillModal();
}

function toggleMilestone(skillId, milestoneId) {
    const skill = skillsData.find(s => s.id === skillId);
    const milestone = skill.milestones.find(m => m.id === milestoneId);
    
    milestone.status = milestone.status === 'COMPLETED' ? 'NOT_STARTED' : 'COMPLETED';
    
    // Update completion percentage
    const completedCount = skill.milestones.filter(m => m.status === 'COMPLETED').length;
    skill.completion = Math.round((completedCount / skill.milestones.length) * 100);
    
    saveData(skillsData);
    viewSkillDetails(skillId);
    updateDashboard();
}

function openAddMilestoneModal(skillId) {
    currentSkillId = skillId;
    const milestoneModal = document.getElementById('milestoneModal');
    if (!milestoneModal) return;
    
    document.getElementById('editMilestoneId').value = '';
    document.getElementById('milestoneName').value = '';
    document.getElementById('milestoneDate').value = '';
    document.getElementById('milestoneModalTitle').textContent = 'Add Milestone';
    document.getElementById('milestoneModal').classList.add('active');
}

function openEditMilestoneModal(skillId, milestoneId) {
    currentSkillId = skillId;
    const skill = skillsData.find(s => s.id === skillId);
    const milestone = skill.milestones.find(m => m.id === milestoneId);
    
    const milestoneModal = document.getElementById('milestoneModal');
    if (!milestoneModal) return;
    
    document.getElementById('editMilestoneId').value = milestoneId;
    document.getElementById('milestoneName').value = milestone.name;
    document.getElementById('milestoneDate').value = milestone.targetDate;
    document.getElementById('milestoneModalTitle').textContent = 'Edit Milestone';
    document.getElementById('milestoneModal').classList.add('active');
}

function closeMilestoneModal() {
    const milestoneModal = document.getElementById('milestoneModal');
    if (milestoneModal) {
        milestoneModal.classList.remove('active');
    }
}

function saveMilestone(event) {
    event.preventDefault();
    
    const milestoneId = document.getElementById('editMilestoneId').value;
    const name = document.getElementById('milestoneName').value;
    const date = document.getElementById('milestoneDate').value;
    
    const skill = skillsData.find(s => s.id === currentSkillId);
    
    if (milestoneId) {
        // Edit existing milestone
        const milestone = skill.milestones.find(m => m.id === milestoneId);
        milestone.name = name;
        milestone.targetDate = date;
    } else {
        // Add new milestone
        skill.milestones.push({
            id: generateId(),
            name: name,
            targetDate: date,
            status: 'NOT_STARTED'
        });
    }
    
    saveData(skillsData);
    closeMilestoneModal();
    viewSkillDetails(currentSkillId);
}

function deleteMilestone(skillId, milestoneId) {
    if (confirm('Delete this milestone?')) {
        const skill = skillsData.find(s => s.id === skillId);
        skill.milestones = skill.milestones.filter(m => m.id !== milestoneId);
        
        // Recalculate completion
        const completedCount = skill.milestones.filter(m => m.status === 'COMPLETED').length;
        skill.completion = skill.milestones.length > 0 
            ? Math.round((completedCount / skill.milestones.length) * 100)
            : 0;
        
        saveData(skillsData);
        viewSkillDetails(skillId);
        updateDashboard();
    }
}

function deleteSkill(skillId) {
    if (confirm('Are you sure you want to delete this skill?')) {
        apiClient.deleteSkill(skillId).then(() => {
            skillsData = skillsData.filter(s => s.id !== skillId);
            saveData(skillsData);
            closeSkillModal();
            updateDashboard();
        }).catch(error => {
            alert('Failed to delete skill: ' + error.message);
        });
    }
}

function openSkillModal(skillId) {
    if (skillId) {
        viewSkillDetails(skillId);
    }
    document.getElementById('skillModal').classList.add('active');
}

function closeSkillModal() {
    document.getElementById('skillModal').classList.remove('active');
}

function openSessionModal(skillId) {
    currentSkillId = skillId;
    document.getElementById('sessionModal').classList.add('active');
    setDefaultDates();
}

function closeSessionModal() {
    document.getElementById('sessionModal').classList.remove('active');
}

function logSession(event) {
    event.preventDefault();

    const date = document.getElementById('sessionDate').value;
    const hours = parseFloat(document.getElementById('sessionHours').value);
    const notes = document.getElementById('sessionNotes').value;

    const skill = skillsData.find(s => s.id === currentSkillId);
    skill.sessions.push({
        id: generateId(),
        date: date,
        hours: hours,
        notes: notes
    });

    saveData(skillsData);
    closeSessionModal();
    updateDashboard();
    alert('Session logged successfully!');
}

// ============ Reports ============
function updateReports() {
    updateLaggingSkillsTable();
    updateMostActiveSkill();
    createCharts();
}

function updateLaggingSkillsTable() {
    const tbody = document.getElementById('laggingSkillsTable');
    const today = new Date();
    const laggingSkills = skillsData.filter(skill => {
        if (skill.archived || skill.completion === 100) return false;
        const target = new Date(skill.targetDate);
        return target < today;
    });

    if (laggingSkills.length === 0) {
        tbody.innerHTML = '<tr><td colspan="4" style="text-align: center; color: var(--gray-text); padding: 2rem;">No lagging skills! 🎉</td></tr>';
        return;
    }

    tbody.innerHTML = laggingSkills.map(skill => {
        const target = new Date(skill.targetDate);
        const today = new Date();
        const daysLate = Math.ceil((today - target) / (1000 * 60 * 60 * 24));

        return `
            <tr>
                <td><strong>${skill.name}</strong></td>
                <td>${skill.completion}%</td>
                <td>${formatDate(skill.targetDate)}</td>
                <td style="color: var(--danger-color);">-${daysLate} days</td>
            </tr>
        `;
    }).join('');
}

function updateMostActiveSkill() {
    const container = document.getElementById('mostActiveSkill');
    let mostActive = null;
    let maxHours = 0;

    skillsData.forEach(skill => {
        const hours = getTotalHours(skill);
        if (hours > maxHours) {
            maxHours = hours;
            mostActive = skill;
        }
    });

    if (!mostActive) {
        container.innerHTML = '<p style="text-align: center; color: var(--gray-text);">Start logging sessions to see your most active skill</p>';
        return;
    }

    container.innerHTML = `
        <div class="most-active-card">
            <div class="most-active-name">${mostActive.name}</div>
            <div class="most-active-hours">${maxHours.toFixed(1)}</div>
            <div class="most-active-label">hours this month</div>
        </div>
    `;
}

function createCharts() {
    // Weekly Chart
    const weeklyCtx = document.getElementById('weeklyChart');
    if (weeklyCtx && charts.weekly) {
        charts.weekly.destroy();
    }
    
    const weeklyData = getWeeklyData();
    if (weeklyCtx && weeklyCtx.getContext) {
        charts.weekly = new Chart(weeklyCtx, {
            type: 'bar',
            data: {
                labels: weeklyData.labels,
                datasets: [{
                    label: 'Hours Studied',
                    data: weeklyData.data,
                    backgroundColor: 'rgba(102, 126, 234, 0.6)',
                    borderColor: 'rgb(102, 126, 234)',
                    borderRadius: 8,
                    borderWidth: 0
                }]
            },
            options: {
                responsive: true,
                plugins: {
                    legend: {
                        display: false
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        ticks: {
                            callback: function(value) {
                                return value + 'h';
                            }
                        }
                    }
                }
            }
        });
    }

    // Progress Chart
    const progressCtx = document.getElementById('progressChart');
    if (progressCtx && charts.progress) {
        charts.progress.destroy();
    }

    if (progressCtx && progressCtx.getContext) {
        const activeSkills = skillsData.filter(s => !s.archived).slice(0, 5);
        charts.progress = new Chart(progressCtx, {
            type: 'doughnut',
            data: {
                labels: activeSkills.map(s => s.name),
                datasets: [{
                    data: activeSkills.map(s => s.completion),
                    backgroundColor: [
                        'rgba(102, 126, 234, 0.8)',
                        'rgba(245, 158, 11, 0.8)',
                        'rgba(16, 185, 129, 0.8)',
                        'rgba(244, 63, 94, 0.8)',
                        'rgba(168, 85, 247, 0.8)'
                    ]
                }]
            },
            options: {
                responsive: true,
                plugins: {
                    legend: {
                        position: 'bottom'
                    }
                }
            }
        });
    }

    // Category Chart
    const categoryCtx = document.getElementById('categoryChart');
    if (categoryCtx && charts.category) {
        charts.category.destroy();
    }

    if (categoryCtx && categoryCtx.getContext) {
        const categoryData = {};
        skillsData.forEach(skill => {
            categoryData[skill.category] = (categoryData[skill.category] || 0) + getTotalHours(skill);
        });

        charts.category = new Chart(categoryCtx, {
            type: 'pie',
            data: {
                labels: Object.keys(categoryData),
                datasets: [{
                    data: Object.values(categoryData),
                    backgroundColor: [
                        'rgba(102, 126, 234, 0.8)',
                        'rgba(245, 158, 11, 0.8)',
                        'rgba(16, 185, 129, 0.8)',
                        'rgba(244, 63, 94, 0.8)',
                        'rgba(168, 85, 247, 0.8)',
                        'rgba(59, 130, 246, 0.8)'
                    ]
                }]
            },
            options: {
                responsive: true,
                plugins: {
                    legend: {
                        position: 'bottom'
                    }
                }
            }
        });
    }
}

// ============ Helper Functions ============
function getWeeklyData() {
    const labels = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
    const data = [0, 0, 0, 0, 0, 0, 0];

    const today = new Date();
    const startOfWeek = new Date(today);
    startOfWeek.setDate(today.getDate() - today.getDay() + 1);

    skillsData.forEach(skill => {
        skill.sessions.forEach(session => {
            const sessionDate = new Date(session.date);
            const dayDiff = Math.floor((sessionDate - startOfWeek) / (1000 * 60 * 60 * 24));
            if (dayDiff >= 0 && dayDiff < 7) {
                data[dayDiff] += session.hours;
            }
        });
    });

    return { labels, data };
}

function getTotalHours(skill) {
    return skill.sessions ? skill.sessions.reduce((sum, s) => sum + s.hours, 0) : 0;
}

function getWeeklyHours() {
    const today = new Date();
    const weekAgo = new Date(today.getTime() - 7 * 24 * 60 * 60 * 1000);

    let total = 0;
    skillsData.forEach(skill => {
        if (skill.sessions) {
            skill.sessions.forEach(session => {
                const sessionDate = new Date(session.date);
                if (sessionDate >= weekAgo) {
                    total += session.hours;
                }
            });
        }
    });
    return total;
}

function formatDate(dateString) {
    if (!dateString) return 'N/A';
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' });
}

function generateId() {
    return '_' + Math.random().toString(36).substr(2, 9);
}

// ============ Data Persistence ============
function saveData(data = skillsData) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(data));
}

function loadData() {
    const data = localStorage.getItem(STORAGE_KEY);
    return data ? JSON.parse(data) : [];
}

function loadDemoData() {
    if (skillsData.length === 0) {
        skillsData = [
            {
                id: generateId(),
                name: 'Learn Java',
                category: 'Programming',
                priority: 'HIGH',
                targetDate: '2026-10-07',
                description: 'Master Java fundamentals and OOP concepts',
                completion: 40,
                archived: false,
                milestones: [
                    { id: generateId(), name: 'Java Basics', targetDate: '2026-05-07', status: 'COMPLETED' },
                    { id: generateId(), name: 'OOP Concepts', targetDate: '2026-06-07', status: 'IN_PROGRESS' },
                    { id: generateId(), name: 'Collections', targetDate: '2026-07-07', status: 'NOT_STARTED' },
                    { id: generateId(), name: 'File I/O', targetDate: '2026-08-07', status: 'NOT_STARTED' },
                    { id: generateId(), name: 'Swing UI', targetDate: '2026-10-07', status: 'NOT_STARTED' }
                ],
                sessions: [
                    { id: generateId(), date: '2026-04-01', hours: 2.5, notes: 'Completed variables and loops' },
                    { id: generateId(), date: '2026-04-02', hours: 3.0, notes: 'Started OOP concepts' },
                    { id: generateId(), date: '2026-04-03', hours: 2.0, notes: 'Inheritance and polymorphism' },
                    { id: generateId(), date: '2026-04-06', hours: 1.5, notes: 'Review of basic concepts' }
                ]
            },
            {
                id: generateId(),
                name: 'Data Structures & Algorithms',
                category: 'Computer Science',
                priority: 'HIGH',
                targetDate: '2026-12-07',
                description: 'Master DSA for interviews',
                completion: 35,
                archived: false,
                milestones: [
                    { id: generateId(), name: 'Arrays & Strings', targetDate: '2026-04-27', status: 'COMPLETED' },
                    { id: generateId(), name: 'Linked Lists', targetDate: '2026-05-27', status: 'IN_PROGRESS' },
                    { id: generateId(), name: 'Trees', targetDate: '2026-06-27', status: 'NOT_STARTED' },
                    { id: generateId(), name: 'Graphs', targetDate: '2026-08-07', status: 'NOT_STARTED' },
                    { id: generateId(), name: 'Dynamic Programming', targetDate: '2026-10-07', status: 'NOT_STARTED' }
                ],
                sessions: [
                    { id: generateId(), date: '2026-04-01', hours: 4.0, notes: 'Array operations and sorting' },
                    { id: generateId(), date: '2026-04-04', hours: 3.5, notes: 'String manipulation problems' }
                ]
            },
            {
                id: generateId(),
                name: 'Learn Guitar',
                category: 'Music',
                priority: 'MEDIUM',
                targetDate: '2027-04-07',
                description: 'Become a proficient guitarist',
                completion: 20,
                archived: false,
                milestones: [
                    { id: generateId(), name: 'Basic Chords', targetDate: '2026-05-07', status: 'IN_PROGRESS' },
                    { id: generateId(), name: 'Fingerpicking', targetDate: '2026-07-07', status: 'NOT_STARTED' },
                    { id: generateId(), name: 'Music Theory Basics', targetDate: '2026-08-07', status: 'NOT_STARTED' }
                ],
                sessions: [
                    { id: generateId(), date: '2026-03-28', hours: 1.5, notes: 'Practiced G and D chords' },
                    { id: generateId(), date: '2026-04-04', hours: 1.0, notes: 'Worked on chord transitions' }
                ]
            }
        ];
        saveData();
    }
}

function exportData() {
    const dataStr = JSON.stringify(skillsData, null, 2);
    const dataBlob = new Blob([dataStr], { type: 'application/json' });
    const url = URL.createObjectURL(dataBlob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `skill-planner-${new Date().toISOString().split('T')[0]}.json`;
    link.click();
}

function importData() {
    const input = document.createElement('input');
    input.type = 'file';
    input.accept = '.json';
    input.onchange = e => {
        const file = e.target.files[0];
        const reader = new FileReader();
        reader.onload = event => {
            try {
                skillsData = JSON.parse(event.target.result);
                saveData();
                updateDashboard();
                alert('Data imported successfully!');
            } catch (error) {
                alert('Error importing data: ' + error.message);
            }
        };
        reader.readAsText(file);
    };
    input.click();
}

function clearAllData() {
    if (confirm('Are you sure? This will delete all your skills and sessions permanently.')) {
        skillsData = [];
        saveData(skillsData);
        updateDashboard();
        alert('All data cleared!');
    }
}

// Close modals on outside click
window.onclick = function(event) {
    const skillModal = document.getElementById('skillModal');
    const sessionModal = document.getElementById('sessionModal');
    const milestoneModal = document.getElementById('milestoneModal');
    
    if (event.target === skillModal) {
        skillModal.classList.remove('active');
    }
    if (event.target === sessionModal) {
        sessionModal.classList.remove('active');
    }
    if (event.target === milestoneModal) {
        milestoneModal.classList.remove('active');
    }
}
