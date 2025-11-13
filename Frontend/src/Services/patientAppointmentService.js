import axios from "axios";
import { API_BASE_URL } from "./api-config";

const getAuthHeaders = () => {
  const token = sessionStorage.getItem("token");
  if (!token) throw new Error("Authentication token not found.");
  return {
    headers: {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json"
    }
  };
};

const handleError = (error, fallbackMessage) => {
  console.error("API call failed:", error);
  const message = error.response?.data?.message || fallbackMessage;
  throw new Error(message);
};

export const patientAppointmentService = {
  bookAppointment: async (dto) => {
    const requiredFields = ["patientId", "doctorId", "appointmentDate", "appointmentTime", "concern", "type", "paymentMethod"];
    for (const field of requiredFields) {
      if (!dto[field]) throw new Error(`Missing required field: ${field}`);
    }

    try {
      const response = await axios.post(`${API_BASE_URL}/patient/appointments/book`, dto, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to book appointment");
    }
  },

  getUpcomingAppointments: async (patientId) => {
    if (!patientId) throw new Error("Patient ID is required.");
    try {
      const response = await axios.get(`${API_BASE_URL}/patient/appointments/upcoming`, {
        params: { patientId },
        ...getAuthHeaders()
      });
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch upcoming appointments");
    }
  },

  getCompletedAppointments: async (patientId) => {
    if (!patientId) throw new Error("Patient ID is required.");
    try {
      const response = await axios.get(`${API_BASE_URL}/patient/appointments/completed`, {
        params: { patientId },
        ...getAuthHeaders()
      });
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch completed appointments");
    }
  },

  getCancelledAppointments: async (patientId) => {
    if (!patientId) throw new Error("Patient ID is required.");
    try {
      const response = await axios.get(`${API_BASE_URL}/patient/appointments/cancelled`, {
        params: { patientId },
        ...getAuthHeaders()
      });
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch cancelled appointments");
    }
  },

  getAppointmentDetails: async (appointmentId) => {
    if (!appointmentId) throw new Error("Appointment ID is required.");
    try {
      const response = await axios.get(`${API_BASE_URL}/patient/appointments/details/${appointmentId}`, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch appointment details");
    }
  },

  getDashboardStats: async (patientId) => {
    if (!patientId) throw new Error("Patient ID is required.");
    try {
      const response = await axios.get(`${API_BASE_URL}/patient/appointments/dashboard/stats`, {
        params: { patientId },
        ...getAuthHeaders()
      });
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch dashboard stats");
    }
  }
};