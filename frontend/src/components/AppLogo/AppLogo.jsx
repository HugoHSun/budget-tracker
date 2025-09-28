import { Typography } from 'antd';
const { Title } = Typography;

const AppLogo = () => {
  return (
    <div style={{ display: "flex", alignItems: "center", gap: "12px" }}>
      <div
        style={{
          width: 32,
          height: 32,
          background: "linear-gradient(135deg, #3b82f6, #6366f1)",
          borderRadius: 8,
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
        }}
      >
        <span style={{fontWeight: "bold", color: "#f9fafb", fontSize: "16px"}}>
          $
        </span>
      </div>
      <Title level={4} style={{margin: 0, color: "#1e293b"}}>
        Finance Tracker
      </Title>
    </div>
  );
}

export default AppLogo;
