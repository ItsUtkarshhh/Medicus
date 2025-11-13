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

export const medicalHistoryService = {
  getFullMedicalHistory: async () => {
    try {
      const response = await axios.get(`${API_BASE_URL}/api/patient/medical-history/all`, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch full medical history");
    }
  },

  getHistoryByAppointmentId: async (appointmentId) => {
    if (!appointmentId) throw new Error("Appointment ID is required.");
    try {
      const response = await axios.get(`${API_BASE_URL}/api/patient/medical-history/appointment/${appointmentId}`, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch history for appointment");
    }
  }
};