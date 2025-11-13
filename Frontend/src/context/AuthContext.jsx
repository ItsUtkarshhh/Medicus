import { createContext, useContext, useState, useEffect } from 'react';

const AuthContext = createContext();

const AuthProvider = ({ children }) => {
  const [role, setRole] = useState(null);
  const [userId, setUserId] = useState(null);
  const [token, setToken] = useState(null);
  const [userData, setUserData] = useState(null);

  useEffect(() => {
    const storedRole = sessionStorage.getItem('role');
    const storedUserId = sessionStorage.getItem('userId');
    const storedToken = sessionStorage.getItem('token');
    const storedData = sessionStorage.getItem('userData');

    if (storedRole) setRole(storedRole);
    if (storedUserId) setUserId(storedUserId);
    if (storedToken) setToken(storedToken);
    if (storedData) setUserData(JSON.parse(storedData));
  }, []);

  useEffect(() => {
    if (role) sessionStorage.setItem('role', role);
    if (userId) sessionStorage.setItem('userId', userId);
    if (token) sessionStorage.setItem('token', token);
    if (userData) sessionStorage.setItem('userData', JSON.stringify(userData));
  }, [role, userId, token, userData]);

  const logout = () => {
    setRole(null);
    setUserId(null);
    setToken(null);
    setUserData(null);
    sessionStorage.clear();
  };

  return (
    <AuthContext.Provider
      value={{
        role,
        userId,
        token,
        userData,
        setRole,
        setUserId,
        setToken,
        setUserData,
        logout
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);

export default AuthProvider;