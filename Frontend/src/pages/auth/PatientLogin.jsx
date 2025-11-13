import React, { useState } from 'react';
import styles from './PatientLogin.module.css';
import { Link, useNavigate } from 'react-router-dom';
import { authService } from '../../Services/authService';
import { useAuth } from '../../context/AuthContext';

const PatientLogin = () => {
  const navigate = useNavigate();
  const { setRole, setUserData } = useAuth();

  const [formData, setFormData] = useState({ email: '', password: '' });
  const [error, setError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [loading, setLoading] = useState(false);

  const emailRegex = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
    setFieldErrors((prev) => ({ ...prev, [name]: '' }));
    setError('');
  };

  const validateForm = () => {
    const errors = {};
    const { email, password } = formData;

    if (!email || !emailRegex.test(email)) errors.email = 'Enter a valid email.';
    if (!password || password.length < 8) errors.password = 'Password must be at least 8 characters.';

    setFieldErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    const isValid = validateForm();
    if (!isValid) {
      setError('Please fix the highlighted errors.');
      setLoading(false);
      return;
    }

    try {
      const profile = await authService.loginPatient(
        formData.email,
        formData.password,
        setRole,
        setUserData
      );

      if (profile?.role?.toUpperCase() === 'PATIENT') {
        navigate('/patient-dashboard');
      } else {
        setError('Access denied. You are not a patient.');
      }
    } catch (err) {
      setError(err.message || 'Login failed. Please check your credentials.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className={styles.formPage}>
      <h2><span>Welcome To,</span> Medicus</h2>
      <div className={styles.formContent}>
        <form className={styles.formInputs} onSubmit={handleSubmit} noValidate>
          {error && <div className={styles.error}>{error}</div>}
          <h3>Login as <span>Patient</span></h3>

          <InputField
            label="Email"
            name="email"
            type="email"
            placeholder="Enter your email"
            value={formData.email}
            onChange={handleChange}
            error={fieldErrors.email}
          />

          <InputField
            label="Password"
            name="password"
            type="password"
            placeholder="Enter your password"
            value={formData.password}
            onChange={handleChange}
            error={fieldErrors.password}
          />

          <button type="submit" id={styles.createAccount} disabled={loading}>
            {loading ? 'Logging in...' : 'Login'}
          </button>

          <hr />

          <p>
            Do not have an account?{' '}
            <Link to="/register-patient" id={styles.registerlink}>Register here</Link>
          </p>
        </form>
      </div>
      <p id={styles.copyright}>&copy; Copyright 2025 | All Rights Reserved</p>
    </div>
  );
};

const InputField = ({ label, name, type, placeholder, value, onChange, error }) => (
  <div>
    <label htmlFor={name}>{label}</label>
    <input
      id={name}
      type={type}
      name={name}
      placeholder={placeholder}
      value={value}
      onChange={onChange}
      autoComplete="off"
      required
    />
    {error && <p className={styles.fieldError}>{error}</p>}
  </div>
);

export default PatientLogin;