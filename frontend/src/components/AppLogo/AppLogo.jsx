import './AppLogo.css';
import { Typography } from 'antd';
const { Title } = Typography;

const AppLogo = () => {
  return (
    <div style={{ display: "flex", alignItems: "center", gap: "12px" }}>
      <div
        style={{
          width: 32,
          height: 32,
          background: "linear-gradient(to right, #2563eb, #9333ea)",
          borderRadius: 8,
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
        }}
      >
        <text style={{fontWeight: "bold", color: "white", fontSize: "16px"}}>$</text>
      </div>
      <Title level={4} style={{ margin: 0, color: "#111827" }}>
        FinanceTracker
      </Title>
    </div>
  );
}

export default AppLogo;