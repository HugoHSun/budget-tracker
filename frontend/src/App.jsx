import { useState, useEffect } from 'react'
import { Button } from 'antd'
import { Element } from 'react-scroll'
import axios from 'axios'
import './App.css'

import NavBar from './components/NavBar/NavBar.jsx'

function App() {
  const [msg, setMsg] = useState('loading…')
  useEffect(() => {
    axios.get('/api/hello').then(r => setMsg(r.data)).catch(() => setMsg('error'))
  }, [])

  return (
    <>
      <NavBar/>

      {/* Home Section */}
      <Element name="home" className="section home-section">
        <h1>Welcome to XXX</h1>
        <p>This is our landing page. Scroll down to see more!</p>
      </Element>

      {/* Features Section */}
      <Element name="features" className="section features-section">
        <h2>Features</h2>
        <ul>
          <li>🚀 Fast and reliable</li>
          <li>🔒 Secure platform</li>
          <li>⚡ Powered by React & Spring Boot</li>
        </ul>
      </Element>

      {/* Join Us Section */}
      <Element name="joinus" className="section joinus-section">
        <h2>Join Us</h2>
        <p>Become part of our community today.</p>
        <div className="btn-group">
          <Button type="primary" href="/signup">Sign Up</Button>
          <Button type="default" href="/login">Login</Button>
        </div>
      </Element>
    </>
  )
}

export default App
