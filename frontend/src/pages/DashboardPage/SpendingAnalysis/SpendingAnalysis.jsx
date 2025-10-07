import { useState } from "react";
import { Button, theme, Layout, Row, Col } from "antd";
import { HomeOutlined, RightOutlined } from "@ant-design/icons";

import budgetVsActualImage from "./assets/BudgetVsActual.png";
import periodComparisonImage from "./assets/PeriodComparison.png";
import spendingByCategoryImage from "./assets/SpendingByCategory.png";
import spendingOverTimeImage from "./assets/SpendingOverTime.png";

import { Pie, Line } from "react-chartjs-2";
import {
  Chart as ChartJS,
  ArcElement,
  Tooltip,
  Legend,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
} from "chart.js";

ChartJS.register(
  ArcElement,
  Tooltip,
  Legend,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title
);

const { Content } = Layout;

export default function SpendingAnalysis() {
  const [page, setPage] = useState(1);
  const {
    token: { colorBgContainer, colorPrimary, borderRadiusLG },
  } = theme.useToken();

  const imgStyle = { width: 70, height: 70, objectFit: "contain", marginBottom: 8 };

  const navigationButtons = (nextPage) => (
    <div
      style={{
        display: "flex",
        justifyContent: "center",
        gap: "1rem",
        marginTop: "1.5rem",
      }}
    >
      <Button shape="circle" icon={<HomeOutlined />} onClick={() => setPage(1)} />
      {nextPage && (
        <Button
          shape="circle"
          type="primary"
          icon={<RightOutlined />}
          onClick={() => setPage(nextPage)}
        />
      )}
    </div>
  );

  const pageButton = (imgSrc, label, targetPage) => (
    <div
      onClick={() => setPage(targetPage)}
      style={{
        cursor: "pointer",
        display: "flex",
        flexDirection: "column",
        alignItems: "center",
        justifyContent: "center",
        padding: "1.5rem",
        borderRadius: borderRadiusLG,
        background: colorBgContainer,
        boxShadow: "0 2px 8px rgba(0,0,0,0.05)",
        minWidth: "120px",
        flex: "1 1 150px",
        textAlign: "center",
        transition: "transform 0.2s ease, box-shadow 0.2s ease",
      }}
      onMouseEnter={(e) => {
        e.currentTarget.style.transform = "scale(1.05)";
        e.currentTarget.style.boxShadow = `0 4px 16px ${colorPrimary}40`;
      }}
      onMouseLeave={(e) => {
        e.currentTarget.style.transform = "scale(1)";
        e.currentTarget.style.boxShadow = "0 2px 8px rgba(0,0,0,0.05)";
      }}
    >
      <img src={imgSrc} alt={label} style={imgStyle} />
      <span style={{ fontWeight: 500, fontSize: "0.95rem" }}>{label}</span>
    </div>
  );

  const spendingByCategoryData = {
    labels: ["Food", "Entertainment", "Transport"],
    datasets: [
      {
        label: "Spending by Category",
        data: [300, 150, 100],
        backgroundColor: [
          "rgba(255, 99, 132, 0.6)",
          "rgba(54, 162, 235, 0.6)",
          "rgba(255, 206, 86, 0.6)",
        ],
        borderColor: [
          "rgba(255, 99, 132, 1)",
          "rgba(54, 162, 235, 1)",
          "rgba(255, 206, 86, 1)",
        ],
        borderWidth: 1,
      },
    ],
  };

  // Line chart data for Spending Over Time
  const spendingOverTimeData = {
    labels: ["Jan", "Feb", "Mar", "Apr", "May", "Jun"], // example months
    datasets: [
      {
        label: "Spending Over Time",
        data: [500, 700, 400, 650, 800, 600], // example data
        borderColor: "rgba(54, 162, 235, 1)",
        backgroundColor: "rgba(54, 162, 235, 0.2)",
        tension: 0.4, // smooth curve
      },
    ],
  };

  const spendingOverTimeOptions = {
    responsive: true,
    plugins: {
      legend: {
        position: "top",
      },
      title: {
        display: true,
        text: "Spending Over Time",
      },
    },
  };

  return (
    <Layout className="subpageLayout">
      <Row justify="space-between" align="middle" className="saving-goals-header">
        <Col>
          <h2 className="saving-goals-title">📊 Spending Analysis</h2>
        </Col>
      </Row>

      <Content
        style={{
          padding: "2rem",
          maxWidth: "900px",
          margin: "0 auto",
          textAlign: "center",
        }}
      >
        {page === 1 && (
          <>
            <div
              style={{
                display: "flex",
                flexWrap: "wrap",
                gap: "1.5rem",
                justifyContent: "center",
                marginTop: "1.5rem",
              }}
            >
              {pageButton(budgetVsActualImage, "Budget vs Actual", 2)}
              {pageButton(periodComparisonImage, "Period Comparison", 3)}
              {pageButton(spendingByCategoryImage, "Spending by Category", 4)}
              {pageButton(spendingOverTimeImage, "Spending Over Time", 5)}
            </div>
          </>
        )}

        {page === 2 && (
          <>
            <h2>Budget vs Actual</h2>
            <p> hahahhahaahahahahahahahah </p>
            {navigationButtons(3)}
          </>
        )}

        {page === 3 && (
          <>
            <h2>Period Comparison</h2>
            <p> lol how tf do i use this </p>
            {navigationButtons(4)}
          </>
        )}

        {page === 4 && (
          <>
            <h2>Spending by Category</h2>
            <div style={{ maxWidth: "400px", margin: "2rem auto" }}>
              <Pie data={spendingByCategoryData} />
            </div>
            {navigationButtons(5)}
          </>
        )}

        {page === 5 && (
          <>
            <h2>Spending Over Time</h2>
            <div style={{ maxWidth: "600px", margin: "2rem auto" }}>
              <Line data={spendingOverTimeData} options={spendingOverTimeOptions} />
            </div>
            <div style={{ display: "flex", justifyContent: "center", marginTop: "1rem" }}>
              <Button shape="circle" icon={<HomeOutlined />} onClick={() => setPage(1)} />
            </div>
          </>
        )}
      </Content>
    </Layout>
  );
}
