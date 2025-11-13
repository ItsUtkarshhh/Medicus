// import React from "react";
// import styles from "./DoctorCard.module.css";

// const DoctorCard = ({ doctor }) => {
//     return (
//         <div className={styles.card}>
//             <div className={styles.newTabIcon}>&rarr;</div>

//             {/* Doctor Info */}
//             <div className={styles.info}>
//                 {/* <h3 className={styles.name}>{doctor.name}</h3> */}
//                 <span className={styles.specialization}>{doctor.specialization}</span>
//                 <div className={styles.contact}>
//                     <p className={styles.phone}>
//                         <span className={styles.icon}><i class="fa-solid fa-phone"></i></span> {doctor.phone}
//                     </p>
//                     <p className={styles.timing}>
//                         <span className={styles.icon}><i class="fa-solid fa-calendar-week"></i></span> {doctor.timing}
//                     </p>
//                 </div>
//             </div>

//             {/* Doctor Image */}
//             <img src={doctor.image} alt={doctor.name} className={styles.doctorImg} />

//             {/* Book Button */}
//             <button className={styles.bookBtn}>{doctor.name}</button>
//         </div>
//     );
// };
// export default DoctorCard;