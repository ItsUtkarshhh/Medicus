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

export const doctorAppointmentService = {
  getUpcomingAppointments: async (doctorId) => {
    if (!doctorId) throw new Error("Doctor ID is required.");
    try {
      const response = await axios.get(`${API_BASE_URL}/doctor/appointments/upcoming`, {
        params: { doctorId },
        ...getAuthHeaders()
      });
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch upcoming appointments");
    }
  },

  getCompletedAppointments: async (doctorId) => {
    if (!doctorId) throw new Error("Doctor ID is required.");
    try {
      const response = await axios.get(`${API_BASE_URL}/doctor/appointments/completed`, {
        params: { doctorId },
        ...getAuthHeaders()
      });
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch completed appointments");
    }
  },

  getCancelledAppointments: async (doctorId) => {
    if (!doctorId) throw new Error("Doctor ID is required.");
    try {
      const response = await axios.get(`${API_BASE_URL}/doctor/appointments/cancelled`, {
        params: { doctorId },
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
      const response = await axios.get(`${API_BASE_URL}/doctor/appointments/details/${appointmentId}`, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch appointment details");
    }
  },

  getDashboardStats: async (doctorId) => {
    if (!doctorId) throw new Error("Doctor ID is required.");
    try {
      const response = await axios.get(`${API_BASE_URL}/doctor/appointments/dashboard/stats`, {
        params: { doctorId },
        ...getAuthHeaders()
      });
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch dashboard stats");
    }
  },

  completeAppointment: async ({ appointmentId, medications, feedback }) => {
    if (!appointmentId?.trim() || !medications?.trim() || !feedback?.trim()) {
      throw new Error("Appointment ID, medications, and feedback are required.");
    }

    try {
      const payload = { appointmentId, medications, feedback };
      const response = await axios.post(`${API_BASE_URL}/doctor/appointments/complete`, payload, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to mark appointment as completed");
    }
  }
};