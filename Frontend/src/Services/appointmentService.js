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

export const appointmentService = {
  rescheduleAppointment: async ({ appointmentId, newDate, newTime }) => {
    console.log("Rescheduling appointment:", { appointmentId, newDate, newTime });
    if (!appointmentId || !newDate || !newTime) {
      throw new Error("Appointment ID, new date, and new time are required.");
    }

    try {
      const payload = {
        appointmentId,
        newDate,
        newTime
      };

      console.log("Reschedule payload:", payload);
      const response = await axios.post(`${API_BASE_URL}/appointments/reschedule`, payload, getAuthHeaders());
      console.log("Reschedule response:", response.data);
      return response.data;
    } catch (error) {
      handleError(error, "Failed to reschedule appointment");
    }
  },

  cancelAppointment: async (appointmentId) => {
    if (!appointmentId) throw new Error("Appointment ID is required to cancel.");

    try {
      const payload = { appointmentId };
      const response = await axios.post(`${API_BASE_URL}/appointments/cancel`, payload, getAuthHeaders());
      return response.data;
    } catch (error) {
      handleError(error, "Failed to cancel appointment");
    }
  }
};