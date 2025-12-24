import axios from 'axios';

// Configure axios defaults if needed
// axios.defaults.withCredentials = true;

const API_BASE = '/api';

export const login = async (username: string, password: string) => {
    const response = await axios.post(`${API_BASE}/auth/app/login`, {
        username,
        password
    });
    
    // Store token if returned. Adjust based on actual response structure.
    // AuthController returns token in result.data.tokenValue (or access_token depending on which endpoint, logic above says tokenValue)
    const { data } = response;
    if (data.code === 200 && data.data && data.data.tokenValue) {
        localStorage.setItem('token', data.data.tokenValue);
    }
    
    return data;
};

export const logout = async () => {
    try {
        await axios.post(`${API_BASE}/auth/app/logout`);
    } finally {
        localStorage.removeItem('token');
    }
};
