import React from 'react';
import styles from './DoctorPreview.module.css';
import DocSlider from './DocSlider';

const DoctorPreview = () => {
  return (
    <div id="doctors" className={styles.docsPreview}>
      <div className={styles.heading}>
        <h2>Explore our heart & soul</h2>
        <h2>
          Our <span>Experts</span> & <span>Specialists</span>
        </h2>
      </div>

      <div className={styles.docSlider}>
        <DocSlider />
      </div>
    </div>
  );
};

export default DoctorPreview;