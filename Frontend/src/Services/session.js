export const getPatientFromStorage = () => {
  try {
    const data = sessionStorage.getItem('userData');
    return data ? JSON.parse(data) : null;
  } catch (err) {
    console.error('Error parsing patient data from sessionStorage:', err);
    return null;
  }
};

export const getUserId = () => {
  return sessionStorage.getItem('userId') || null;
};

export const getUserRole = () => {
  return sessionStorage.getItem('role') || null;
};

export const clearSession = () => {
  sessionStorage.clear();
};