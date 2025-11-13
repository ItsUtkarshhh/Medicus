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

export const doctorScheduleService = {
  getLeaveDates: async (doctorId) => {
    if (!doctorId) throw new Error("Doctor ID is required to fetch leave dates.");
    try {
      const response = await axios.get(`${API_BASE_URL}/doctors/${doctorId}/leave-dates`, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to fetch leave dates");
    }
  },

  saveLeaveDates: async (doctorId, leaveDatesArray) => {
    if (!doctorId || !Array.isArray(leaveDatesArray)) {
      throw new Error("Doctor ID and leaveDates array are required.");
    }

    try {
      const payload = { leaveDates: leaveDatesArray };
      const response = await axios.post(`${API_BASE_URL}/doctors/${doctorId}/leave-dates`, payload, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to save leave dates");
    }
  },

  isLeaveDate: async (doctorId, date) => {
    if (!doctorId || !date) throw new Error("Doctor ID and date are required to check leave.");
    try {
      const response = await axios.get(`${API_BASE_URL}/doctors/${doctorId}/leave-dates/${date}`, getAuthHeaders());
      return response.data?.isLeave || false;
    } catch (error) {
      handleError(error, "Failed to check leave status for date");
    }
  }
};