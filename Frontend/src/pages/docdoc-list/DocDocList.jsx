// import React, { useState } from "react";
// import DoctorCard from "./DoctorCard";
// import styles from "./DocDocList.module.css";
// import docCard from "../../assets/docimage.png";
// import FooterPage from "../../components/footer/FooterPage";
// import DoctorNavbar from "../../components/navbars/DoctorNavbar";

// const DocDocList = () => {
//     const [search, setSearch] = useState("");
//     const [specialization, setSpecialization] = useState("");

//     const doctors = [
//         {
//             id: 1,
//             name: "Dr. Aisha Verma",
//             specialization: "Cardiologist",
//             phone: "+91-98765 43210",
//             timing: "Mon, 10:00 AM - 11:00 AM",
//             image: docCard
//         },
//         {
//             id: 2,
//             name: "Dr. Rohan Mehta",
//             specialization: "Dentist",
//             phone: "+91-91234 56789",
//             timing: "Tue, 2:00 PM - 3:00 PM",
//             image: docCard,
//         },
//         {
//             id: 3,
//             name: "Dr. Sneha Kapoor",
//             specialization: "Neurologist",
//             phone: "+91-99887 77665",
//             timing: "Wed, 4:00 PM - 5:00 PM",
//             image: docCard,
//         },
//         {
//             id: 4,
//             name: "Dr. Kanak Sharma",
//             specialization: "Neurologist",
//             phone: "+91-99887 77665",
//             timing: "Wed, 4:00 PM - 5:00 PM",
//             image: docCard,
//         },
//         {
//             id: 5,
//             name: "Dr. Nikita Mehta",
//             specialization: "Cardiologist",
//             phone: "+91-98765 43210",
//             timing: "Mon, 10:00 AM - 11:00 AM",
//             image: docCard
//         },
//         {
//             id: 6,
//             name: "Dr. Ajinkya Verma",
//             specialization: "Dentist",
//             phone: "+91-91234 56789",
//             timing: "Tue, 2:00 PM - 3:00 PM",
//             image: docCard,
//         },
//         {
//             id: 7,
//             name: "Dr. Janvi Sharma",
//             specialization: "Neurologist",
//             phone: "+91-99887 77665",
//             timing: "Wed, 4:00 PM - 5:00 PM",
//             image: docCard,
//         },
//         {
//             id: 8,
//             name: "Dr. Namrata Kapoor",
//             specialization: "Neurologist",
//             phone: "+91-99887 77665",
//             timing: "Wed, 4:00 PM - 5:00 PM",
//             image: docCard,
//         },
//         {
//             id: 9,
//             name: "Dr. Vivek Mehta",
//             specialization: "Cardiologist",
//             phone: "+91-98765 43210",
//             timing: "Mon, 10:00 AM - 11:00 AM",
//             image: docCard
//         },
//         {
//             id: 10,
//             name: "Dr. Shubh Oberoi",
//             specialization: "Dentist",
//             phone: "+91-91234 56789",
//             timing: "Tue, 2:00 PM - 3:00 PM",
//             image: docCard,
//         },
//         {
//             id: 11,
//             name: "Dr. Isha Sharma",
//             specialization: "Neurologist",
//             phone: "+91-99887 77665",
//             timing: "Wed, 4:00 PM - 5:00 PM",
//             image: docCard,
//         },
//         {
//             id: 12,
//             name: "Dr. Tripti Kapoor",
//             specialization: "Neurologist",
//             phone: "+91-99887 77665",
//             timing: "Wed, 4:00 PM - 5:00 PM",
//             image: docCard,
//         }
//     ]

//     const filteredDoctors = doctors.filter(
//         (doctor) =>
//             doctor.name.toLowerCase().includes(search.toLowerCase()) &&
//             (specialization === "" || doctor.specialization === specialization)
//     );

//     return (
//         <>
//         <DoctorNavbar />
//         <div className={styles.doctorsContainer}>

//             {/* Heading */}
//             <h1 className={styles.title}>
//                 <span>Collaborate. Consult. Care.</span>
//             </h1>

//             {/* Search */}
//             <div className={styles.controls}>
//                 <div className={styles.searchWrapper}>
//                     <input
//                         type="text"
//                         placeholder="Enter Doctor's Name"
//                         value={search}
//                         onChange={(e) => setSearch(e.target.value)}
//                     />
//                     <button className={styles.searchBtn}>
//                         <span className={styles.searchIcon}><i class="fa fa-search" aria-hidden="true"></i></span>
//                     </button>
//                 </div>

//                 {/* Dropdown */}
//                 <div className={styles.dropdownWrapper}>
//                     <label>Sort with specialisation :</label>
//                     <select
//                         value={specialization}
//                         onChange={(e) => setSpecialization(e.target.value)}
//                     >
//                         <option value="">Select</option>
//                         <option value="Dentist">Dentist</option>
//                         <option value="Cardiologist">Cardiologist</option>
//                         <option value="Neurologist">Neurologist</option>
//                     </select>
//                 </div>
//             </div>

//             {/* Doctors Cards */}
//             <div className={styles.doctorsGrid}>
//                 {filteredDoctors.map((doctor, index) => (
//                     <DoctorCard key={index} doctor={doctor} />
//                 ))}
//             </div>
//         </div>
//         <FooterPage />
//         </>
//     );
// };
// export default DocDocList;