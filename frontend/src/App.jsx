import { Button } from 'antd'
import { Element } from 'react-scroll'
import { Routes, Route, useNavigate } from 'react-router-dom'
import { AuthGuard, PublicOnly } from "@/auth/AuthGuard";
import './App.css'

import NavBar from './components/NavBar/NavBar.jsx'
import Signup from './pages/Signup.jsx'
import Login from './pages/Login.jsx'
import Dashboard from './pages/DashboardPage/Dashboard.jsx'
import '@ant-design/v5-patch-for-react-19'

function LandingPage() {
  const navigate = useNavigate();

  return (
    <>
      <NavBar/>

      {/* Home Section */}
      <Element name="home" className="section home-section">
        <h1>Your Personal Finance & Budget Tracker</h1>
        <p>Take control of your financial well-being.
          Our platform helps you mange expenses, <br></br>track budgets, and stay on top of your saving goals with ease.</p>
      </Element>

      {/* Features Section */}
      <Element name="features" className="section features-section">
        <h2>Why Choose Us?</h2>
        <div className="features-grid">
          <div className="feature-card">
            <h3>💳 All-in-One Tracking</h3>
            <p>Keep every expense in one place, across all accounts and payment methods</p>
          </div>
          <div className="feature-card">
            <h3>📊 Smarter Insights</h3>
            <p>Visualize your spending habits with clean, interactive charts and reports</p>
          </div>
          <div className="feature-card">
            <h3>🎯 Goal-Driven Saving</h3>
            <p>Set clear goals and stay motivated as you track your progress</p>
          </div>
          <div className="feature-card">
            <h3>📉 Personalized Budgets</h3>
            <p>Create flexible budgets with instant alerts when you overspend</p>
          </div>
        </div>
      </Element>

      {/* Join Us Section */}
      <Element name="joinus" className="section joinus-section">
        <h2>Join Us</h2>
        <p>Start your journey towards smarter money management today</p>

        <Button
          type="primary"
          size="large"
          className="joinus-btn"
          onClick={() => navigate("/signup")}
        >
          Create your free account
        </Button>

        <div className="joinus-secondary">
          <Button type="link" size="large" onClick={() => navigate("/login")}>
            I already have an account
          </Button>
        </div>
      </Element>
    </>
  )
}

function App() {
  return (
    <Routes>
      {/* Landing Page */}
      <Route path="/" element={<LandingPage />} />

      {/* Auth Pages */}
      <Route path="/signup" element={<PublicOnly><Signup /></PublicOnly>} />
      <Route path="/login" element={<PublicOnly><Login /></PublicOnly>} />

      {/* Dashboard page */}
      <Route path="/dashboard" element={<AuthGuard><Dashboard /></AuthGuard>} />
    </Routes>
  );
}

export default App;
