import { Menu } from "antd";
import { Link } from "react-scroll"; // smooth scrolling
import { Link as RouterLink } from "react-router-dom"; // for routing
import "./NavBar.css"; // import styles

const NavBar = () => {
  return (
    <div className="navbar">
      <Menu mode="horizontal" theme="light">
        <Menu.Item key="home">
          <Link to="home" smooth={true} duration={500}>
            Home
          </Link>
        </Menu.Item>
        <Menu.Item key="features">
          <Link to="features" smooth={true} duration={500}> 
            Features
          </Link>
        </Menu.Item>
        <Menu.Item key="joinus">
          <Link to="joinus" smooth={true} duration={500}>
            Join Us
          </Link>
        </Menu.Item>
        <Menu.Item key="dashboard">
          <RouterLink to="/dashboard">Dashboard</RouterLink>
        </Menu.Item>
      </Menu>
      
    </div>
  );
};

export default NavBar;
