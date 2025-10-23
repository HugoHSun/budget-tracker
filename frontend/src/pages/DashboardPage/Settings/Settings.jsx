import { Row, Col, Layout, Button, Popconfirm } from "antd";
import './Settings.css';
import {useAuth} from "@/auth/AuthProvider.js";
import {useNavigate} from "react-router-dom";

//Components:
import CategoryManagement from "@/pages/DashboardPage/Settings/Categories/CategoryManagement.jsx";
import GoalThresholdSettings from "@/pages/DashboardPage/Settings/GoalThresholdSettings";

export default function Settings() {
  const { logout } = useAuth();
  const { navigate } = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate("/login", { replace: true });
  };

  return (
    <>
      <Layout className="subpageLayout">
        <Row justify="space-between" align="middle">
          <Col>
            <h2 style={{ margin: 0}}>⚙️ Settings</h2>
          </Col>
        </Row>

        { /* Goal alert thresholds */ }
        <GoalThresholdSettings />

        { /* Category Management */ }
        <CategoryManagement />

        { /* Logout button */}
        <Row>
          <Popconfirm
            title="Logout"
            description="Are you sure you want to log out?"
            okText="Yes"
            cancelText="No"
            onConfirm={handleLogout}
          >
            <Button className="logout-button">
              Logout
            </Button>
          </Popconfirm>
        </Row>

      </Layout>
    </>
  )
}
