import { useEffect, useState } from "react";
import { Button, Drawer, Grid } from "antd";
import {Link, scroller} from "react-scroll";
import { useNavigate } from "react-router-dom";
import {
  MenuOutlined,
  CloseOutlined,
  LoginOutlined,
  UserAddOutlined,
} from "@ant-design/icons";

import AppLogo from "@/components/AppLogo/AppLogo.jsx";
import "./NavBar.css";

const { useBreakpoint } = Grid;

const NavBar = () => {
  const navigate = useNavigate();
  const screens = useBreakpoint();
  const [open, setOpen] = useState(false);
  const [scrolled, setScrolled] = useState(false);

  // Add elevation + solid background when user scrolls past hero
  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 8);
    onScroll();
    window.addEventListener("scroll", onScroll, { passive: true });
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

  return (
    <header className={`navbar ${scrolled ? "navbar--scrolled" : ""}`} role="navigation" aria-label="Primary">
      <div className="navbar__inner">
        {/* Brand */}
        <button className="navbar__brand" onClick={() => scroller.scrollTo("home", { smooth: true, duration: 500, offset: -80 })} aria-label="Go to home">
          <AppLogo />
        </button>

        {/* Desktop links */}
        <nav className="navbar__links" aria-label="Section links">
          <Link to="home" spy smooth duration={500} offset={-80} activeClass="is-active">
            Home
          </Link>
          <Link to="features" spy smooth duration={500} offset={-80} activeClass="is-active">
            Features
          </Link>
          <Link to="joinus" spy smooth duration={500} offset={-80} activeClass="is-active">
            Join Us
          </Link>
        </nav>

        {/* Desktop actions */}
        <div className="navbar__actions">
          <Button
            type="text"
            icon={<LoginOutlined />}
            onClick={() => navigate("/login")}
          >
            Login
          </Button>
          <Button
            type="primary"
            icon={<UserAddOutlined />}
            onClick={() => navigate("/signup")}
          >
            Sign Up
          </Button>
        </div>

        {/* Mobile hamburger (shown when md breakpoint is false) */}
        {!screens.md && (
          <Button
            className="navbar__hamburger"
            type="text"
            icon={<MenuOutlined />}
            aria-label="Open menu"
            onClick={() => setOpen(true)}
          />
        )}

        {/* Mobile drawer */}
        <Drawer
          className="navbar__drawer"
          title="Menu"
          closeIcon={<CloseOutlined />}
          placement="right"
          open={open}
          onClose={() => setOpen(false)}
          bodyStyle={{ padding: 0 }}
        >
          <div className="drawer__content">
            <div className="drawer__links">
              <Link
                to="home"
                spy
                smooth
                duration={500}
                offset={-80}
                onClick={() => setOpen(false)}
              >
                Home
              </Link>
              <Link
                to="features"
                spy
                smooth
                duration={500}
                offset={-80}
                onClick={() => setOpen(false)}
              >
                Features
              </Link>
              <Link
                to="joinus"
                spy
                smooth
                duration={500}
                offset={-80}
                onClick={() => setOpen(false)}
              >
                Join Us
              </Link>
            </div>

            <div className="drawer__actions">
              <Button
                block
                type="default"
                icon={<LoginOutlined />}
                onClick={() => {
                  setOpen(false);
                  navigate("/login");
                }}
              >
                Login
              </Button>
              <Button
                block
                type="primary"
                icon={<UserAddOutlined />}
                onClick={() => {
                  setOpen(false);
                  navigate("/signup");
                }}
              >
                Sign Up
              </Button>
            </div>
          </div>
        </Drawer>
      </div>
    </header>
  );
};

export default NavBar;
