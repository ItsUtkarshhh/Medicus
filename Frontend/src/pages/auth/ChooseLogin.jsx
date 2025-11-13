import React from 'react'
import styles from './ChooseLogin.module.css'
import DocImage from '../../assets/DocImage.png'
import { Link } from 'react-router-dom';

const ChooseLogin = () => {
  return (
    <div className = {styles.chooseLoginPage}>
      <h2><span>Welcome to,</span> Medicus</h2>
      <div className = {styles.container}>
        <h2>Choose your role</h2>
        <div className = {styles.loginOptions}>
          <Link to ="/register-patient" className = {styles.card}>Patient</Link>
          <Link to ="/register-doctor" className = {styles.card}>Doctor</Link>
        </div>
      </div>
      <p id = {styles.copyright}>&copy; Copyright 2025 | All Rights Reserved</p>
      <img src = {DocImage} alt="Doctor Image" />
    </div>
  )
}

export default ChooseLogin