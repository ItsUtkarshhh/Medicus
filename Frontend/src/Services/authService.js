import axios from 'axios';
import { API_BASE_URL } from './api-config';
import { doctorService } from './doctorService';
import { patientService } from './patientService';

export const authService = {
  registerPatient: async (formData) => {
    try {
      validateRequiredFields(formData, 'Patient');
      const response = await axios.post(`${API_BASE_URL}/auth/register/patient`, formData, {
        headers: { 'Content-Type': 'application/json' }
      });
      return response.data;
    } catch (error) {
      handleRegistrationError(error, 'Patient');
    }
  },

  registerDoctor: async (formData) => {
    try {
      validateRequiredFields(formData, 'Doctor');
      const response = await axios.post(`${API_BASE_URL}/auth/register/doctor`, formData, {
        headers: { 'Content-Type': 'application/json' }
      });
      return response.data;
    } catch (error) {
      handleRegistrationError(error, 'Doctor');
    }
  },

  loginPatient: async (email, password, setRole, setUserData) => {
    try {
      sessionStorage.clear();

      const response = await axios.post(`${API_BASE_URL}/auth/login/patient`, { email, password });
      const { id, email: userEmail, role, token } = response.data;

      storeSessionData({ id, email: userEmail, role, token });
      setRole(role);

      const profile = await patientService.getPatientProfileByUserId(id);
      setUserData(profile);
      sessionStorage.setItem('userData', JSON.stringify(profile));

      return response.data;
    } catch (error) {
      handleLoginError(error, 'Patient');
    }
  },

  loginDoctor: async (email, password, setRole, setUserData) => {
    try {
      sessionStorage.clear();

      const response = await axios.post(`${API_BASE_URL}/auth/login/doctor`, { email, password });
      const { id, email: userEmail, role, token } = response.data;

      storeSessionData({ id, email: userEmail, role, token });
      setRole(role);

      const profile = await doctorService.getDoctorProfileByUserId(id);
      setUserData(profile);
      sessionStorage.setItem('userData', JSON.stringify(profile));
      console.log("Doctor Profile Data:", profile);

      return response.data;
    } catch (error) {
      handleLoginError(error, 'Doctor');
    }
  },

  logoutUser: (setRole, setUserData) => {
    sessionStorage.clear();
    if (setRole) setRole('DEFAULT');
    if (setUserData) setUserData(null);
  }
};

function validateRequiredFields(formData, role) {
  const requiredFields = ['email', 'password', 'confirmPassword'];
  for (const field of requiredFields) {
    if (!formData[field]) {
      throw new Error(`${role} registration failed: ${field} is required`);
    }
  }
}

function storeSessionData({ id, email, role, token }) {
  sessionStorage.setItem('token', token);
  sessionStorage.setItem('role', role);
  sessionStorage.setItem('userId', id);
  sessionStorage.setItem('userEmail', email);
}

function handleLoginError(error, role) {
  if (error.response?.status === 401) {
    throw new Error('Invalid email or password');
  }
  if (error.response?.status === 400) {
    throw new Error(error.response.data?.message || 'Invalid input');
  }
  throw new Error(`${role} login failed. Please try again.`);
}

function handleRegistrationError(error, role) {
  if (error.response?.status === 409) {
    throw new Error(`${role} email already registered`);
  }
  if (error.response?.status === 400) {
    throw new Error(error.response.data?.message || 'Invalid input');
  }
  throw new Error(`${role} registration failed. Please try again.`);
}