import { Navigate } from 'react-router-dom';

const PrivateRoute = ({ children, role }) => {
  const token = sessionStorage.getItem('token');
  const userRole = sessionStorage.getItem('role');

  if (!token || userRole !== role) {
    return <Navigate to="/choose-login" />;
  }

  return children;
};

export default PrivateRoute;