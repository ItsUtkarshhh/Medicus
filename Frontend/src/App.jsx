import { Routes, Route } from 'react-router-dom';
import DoctorReg from './pages/auth/DoctorReg.jsx';
import PatientReg from './pages/auth/PatientReg.jsx';
import DoctorLogin from './pages/auth/DoctorLogin.jsx';
import PatientLogin from './pages/auth/PatientLogin.jsx';
import ChooseLogin from './pages/auth/ChooseLogin.jsx';
import Home from './pages/Home.jsx';
import DoctorDashboard from './pages/doc-dashboard/DoctorDashboard.jsx';
import DoctorProfile from './pages/doc-profile/DocProfile.jsx';
import PatientDashboard from './pages/patients-dashboard/PatientDashboard.jsx';
import PatientProfile from './pages/patients-profile/PatientsProfile.jsx';
import PatientDocList from './pages/patientsdoc-list/PatientDocList.jsx';
import BookAppointment from './pages/book-appointment/BookAppointment.jsx';
import PatientsHome from './pages/patients-home/PatientsHome.jsx';
import PatientHandleAppointment from './pages/handle-appointment/PatientHandleAppointment.jsx';
import DoctorHandleAppointment from './pages/handle-appointment/DoctorHandleAppointment.jsx';
import NotFound from './pages/NotFound.jsx';
import PrivateRoute from './components/PrivateRoutes.jsx';

const App = () => {
  return (
    <>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/choose-login" element={<ChooseLogin />} />
        <Route path="/register-doctor" element={<DoctorReg />} />
        <Route path="/register-patient" element={<PatientReg />} />
        <Route path="/login-doctor" element={<DoctorLogin />} />
        <Route path="/login-patient" element={<PatientLogin />} />
        
        <Route path="/patient-home" element={
          <PrivateRoute role="PATIENT">
            <PatientsHome />
          </PrivateRoute>
        } />
        
        <Route path="/doctor-dashboard" element={
          <PrivateRoute role="DOCTOR">
            <DoctorDashboard />
          </PrivateRoute>
        } />
        
        <Route path="/doctor-profile" element={
          <PrivateRoute role="DOCTOR">
            <DoctorProfile />
          </PrivateRoute>
        } />

        <Route path="/patient-dashboard" element={
          <PrivateRoute role="PATIENT">
            <PatientDashboard />
          </PrivateRoute>
        } />

        <Route path="/patient-profile" element={
          <PrivateRoute role="PATIENT">
            <PatientProfile />
          </PrivateRoute>
        } />

        <Route path="/patient-doctorlist" element={
          <PrivateRoute role="PATIENT">
            <PatientDocList />
          </PrivateRoute>
        } />
        
        <Route path="/book-appointment" element={
          <PrivateRoute role="PATIENT" >
            <BookAppointment />
          </PrivateRoute>
        } />

        <Route path="/patient-handle-appointment" element={
          <PrivateRoute role="PATIENT">
            <PatientHandleAppointment />
          </PrivateRoute>
        } />

        <Route path="/doctor-handle-appointment" element={
          <PrivateRoute role="DOCTOR">
            <DoctorHandleAppointment />
          </PrivateRoute>
        } />

        <Route path="*" element={<NotFound/>} />
      </Routes>
    </>
  );
};

export default App;