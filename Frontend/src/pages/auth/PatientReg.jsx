import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import styles from './PatientReg.module.css';
import googlelogo from '../../assets/googlelogo.webp';
import { authService } from '../../Services/authService';

const PatientReg = () => {
  const navigate = useNavigate();

  const initialFormState = {
    name: '',
    email: '',
    phoneNumber: '',
    dateOfBirth: '',
    gender: '',
    password: '',
    confirmPassword: ''
  };

  const [formData, setFormData] = useState(initialFormState);
  const [error, setError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [loading, setLoading] = useState(false);

  const emailRegex = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;
  const phoneRegex = /^[6-9]\d{9}$/;
  const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/;

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
    setFieldErrors((prev) => ({ ...prev, [name]: '' }));
    setError('');
  };

  const validateForm = () => {
    const errors = {};
    const { name, email, phoneNumber, dateOfBirth, gender, password, confirmPassword } = formData;

    if (!name.trim()) errors.name = 'Name is required.';
    if (!email || !emailRegex.test(email)) errors.email = 'Valid email is required.';
    if (!phoneNumber || !phoneRegex.test(phoneNumber)) errors.phoneNumber = 'Phone must start with 6-9 and be 10 digits.';
    if (!dateOfBirth || new Date(dateOfBirth) > new Date()) errors.dateOfBirth = 'Valid DOB is required.';
    if (!gender) errors.gender = 'Gender is required.';
    if (!password || !passwordRegex.test(password)) {
      errors.password = 'Password must be at least 8 characters, include uppercase, lowercase, number, and special character.';
    }
    if (password !== confirmPassword) errors.confirmPassword = 'Passwords do not match.';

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
      const payload = { ...formData };
      await authService.registerPatient(payload);
      navigate('/login-patient');
    } catch (err) {
      setError(err.message || 'Something went wrong. Please try again.');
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
          <h3>Register as <span>Patient</span></h3>

          <InputField
            label="Full Name"
            name="name"
            type="text"
            placeholder="Enter your full name"
            value={formData.name}
            onChange={handleChange}
            error={fieldErrors.name}
          />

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
            label="Phone Number"
            name="phoneNumber"
            type="tel"
            placeholder="Enter your number"
            value={formData.phoneNumber}
            onChange={handleChange}
            error={fieldErrors.phoneNumber}
          />

          <InputField
            label="Date of Birth"
            name="dateOfBirth"
            type="date"
            value={formData.dateOfBirth}
            onChange={handleChange}
            max={new Date().toISOString().split('T')[0]}
            error={fieldErrors.dateOfBirth}
          />

          <div>
            <label htmlFor="gender">Gender</label>
            <select
              id="gender"
              name="gender"
              value={formData.gender}
              onChange={handleChange}
              required
            >
              <option value="">Select</option>
              <option value="F">Female</option>
              <option value="M">Male</option>
              <option value="O">Prefer not to say</option>
            </select>
            {fieldErrors.gender && <p className={styles.fieldError}>{fieldErrors.gender}</p>}
          </div>

          <InputField
            label="Create Password"
            name="password"
            type="password"
            placeholder="Enter your password"
            value={formData.password}
            onChange={handleChange}
            error={fieldErrors.password}
          />

          <InputField
            label="Confirm Password"
            name="confirmPassword"
            type="password"
            placeholder="Re-enter your password"
            value={formData.confirmPassword}
            onChange={handleChange}
            error={fieldErrors.confirmPassword}
          />

          <button type="submit" id={styles.createAccount} disabled={loading}>
            {loading ? 'Creating Account...' : 'Create Account'}
          </button>

          <hr />

          <p>Already have an account? Then Login below</p>
          <Link id={styles.loginviaGoogle}>
            Login via Google<img src={googlelogo} alt="Google" />
          </Link>
          <Link to="/login-patient" id={styles.loginviaCred}>
            Login via Credentials
          </Link>
        </form>
      </div>
      <p id={styles.copyright}>&copy; Copyright 2025 | All Rights Reserved</p>
    </div>
  );
};

const InputField = ({ label, name, type, placeholder, value, onChange, error, max }) => (
  <div>
    <label htmlFor={name}>{label}</label>
    <input
      id={name}
      type={type}
      name={name}
      placeholder={placeholder}
      value={value}
      onChange={onChange}
      max={max}
      required
    />
    {error && <p className={styles.fieldError}>{error}</p>}
  </div>
);

export default PatientReg;