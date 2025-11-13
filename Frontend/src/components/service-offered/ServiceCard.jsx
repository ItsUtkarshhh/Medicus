import React from 'react'
import styles from './ServiceCard.module.css'

const ServiceCard = ({ imageURL, imagetext, cardTitle, cardContent }) => {
  return (
    <div className = {styles.serviceCard}>
      <img src={imageURL} alt={imagetext} />
      <h3>{cardTitle}</h3>
      <p>{cardContent}</p>
    </div>
  )
}

export default ServiceCard