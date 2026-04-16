// ============ API Configuration ============
const API_BASE_URL = 'http://localhost:8080/api';
const USE_API = true; // Set to false to use localStorage instead

// ============ API Helper Functions ============
async function makeRequest(endpoint, method = 'GET', data = null) {
    const url = `${API_BASE_URL}${endpoint}`;
    const options = {
        method: method,
        headers: {
            'Content-Type': 'application/json'
        }
    };

    if (data) {
        options.body = JSON.stringify(data);
    }

    try {
        const response = await fetch(url, options);
        
        if (!response.ok) {
            throw new Error(`API Error: ${response.status} ${response.statusText}`);
        }
        
        return await response.json();
    } catch (error) {
        console.error(`Request failed for ${endpoint}:`, error);
        throw error;
    }
}

// ============ Skills API ============
async function fetchAllSkills() {
    if (!USE_API) {
        return loadData();
    }
    
    try {
        return await makeRequest('/skills');
    } catch (error) {
        console.error('Failed to fetch skills:', error);
        return [];
    }
}

async function fetchSkill(skillId) {
    if (!USE_API) {
        const data = loadData();
        return data.find(s => s.id === skillId);
    }
    
    try {
        return await makeRequest(`/skills/${skillId}`);
    } catch (error) {
        console.error('Failed to fetch skill:', error);
        return null;
    }
}

async function createSkill(skillData) {
    if (!USE_API) {
        const data = loadData();
        skillData.id = generateId();
        skillData.milestones = skillData.milestones || [];
        skillData.sessions = skillData.sessions || [];
        data.push(skillData);
        saveData(data);
        return skillData;
    }
    
    try {
        const newSkill = await makeRequest('/skills', 'POST', {
            name: skillData.name,
            category: skillData.category,
            targetDate: skillData.targetDate,
            priority: skillData.priority,
            description: skillData.description
        });
        return newSkill;
    } catch (error) {
        console.error('Failed to create skill:', error);
        throw error;
    }
}

async function updateSkill(skillId, skillData) {
    if (!USE_API) {
        const data = loadData();
        const index = data.findIndex(s => s.id === skillId);
        if (index !== -1) {
            data[index] = { ...data[index], ...skillData };
            saveData(data);
            return data[index];
        }
    }
    
    try {
        return await makeRequest(`/skills/${skillId}`, 'PUT', skillData);
    } catch (error) {
        console.error('Failed to update skill:', error);
        throw error;
    }
}

async function deleteSkill(skillId) {
    if (!USE_API) {
        const data = loadData();
        const filtered = data.filter(s => s.id !== skillId);
        saveData(filtered);
        return { message: 'Skill deleted' };
    }
    
    try {
        return await makeRequest(`/skills/${skillId}`, 'DELETE');
    } catch (error) {
        console.error('Failed to delete skill:', error);
        throw error;
    }
}

async function fetchStats() {
    if (!USE_API) {
        return null;
    }
    
    try {
        return await makeRequest('/stats');
    } catch (error) {
        console.error('Failed to fetch stats:', error);
        return null;
    }
}

// ============ Export all functions ============
window.apiClient = {
    fetchAllSkills,
    fetchSkill,
    createSkill,
    updateSkill,
    deleteSkill,
    fetchStats
};
