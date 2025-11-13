import React from 'react'
import Hero from '../components/Hero'
import ServiceOffered from '../components/service-offered/ServiceOffered'
import DocPreview from '../components/doc-preview/DocPreview'
import GetInTouch from '../components/getintouch/GetInTouch'
import About from '../components/about/About.jsx'
import FooterPage from '../components/footer/FooterPage'
import styles from './Home.module.css'
import NavbarSwitcher from '../components/NavbarSwitcher'

const Home = () => {
  return (
    <div className = {styles.homepage}>
        <NavbarSwitcher />
        <Hero />
        <ServiceOffered />
        <DocPreview />
        <About />
        <GetInTouch />
        <FooterPage />
    </div>
  )
}

export default Home