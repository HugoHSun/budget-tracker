import { useMemo, useState } from "react";
import { theme, Layout, Row, Col, Segmented, Select, DatePicker } from "antd";

import { useCategoriesQuery } from "@/queries/useCategoriesQuery";
import { useTransactionsQuery } from "@/queries/useTransactionsQuery";
import { useBudgetsQuery } from "@/queries/useBudgetsQuery";

import budgetVsActualImage from "./assets/BudgetVsActual.png";
import periodComparisonImage from "./assets/PeriodComparison.png";
import spendingByCategoryImage from "./assets/SpendingByCategory.png";
import spendingOverTimeImage from "./assets/SpendingOverTime.png";

import "./SpendingAnalysis.css";

import BudgetVsActual, { clampRangeTo12 } from "./AnalysisCharts/BudgetVsActual";
import PeriodComparisonBarChart, { generatePeriods, getComparisonData } from "./AnalysisCharts/PeriodComparison";
import { SpendingByCategoryPieChart, SpendingByCategoryBarChart } from "./AnalysisCharts/SpendingByCategory";
import SpendingOverTime, { buildSpendingOverTimeSeries } from "./AnalysisCharts/SpendingOverTime";


import { Line } from "react-chartjs-2";
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title as ChartTitle,
  Tooltip,
  Legend,
} from "chart.js";

ChartJS.register(
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  ChartTitle,
  Tooltip,
  Legend
);

const { Content } = Layout;

export default function SpendingAnalysis() {
  const {
    token: { colorBgContainer, colorPrimary, borderRadiusLG },
  } = theme.useToken();

  const { data: categories = [] } = useCategoriesQuery();
  const { data: transactions = [], isLoading: txnsLoading } = useTransactionsQuery();
  const { data: budgets = [], isLoading: budgetsLoading } = useBudgetsQuery();

  const [page, setPage] = useState(1);

  const pageTitles = {
    1: "📊 Spending Analysis",
    2: "📊 Spending Analysis : Budget vs Actual",
    3: "📊 Spending Analysis : Period Comparison",
    4: "📊 Spending Analysis : Spending by Category",
    5: "📊 Spending Analysis : Spending Over Time",
  };

  const imgStyle = { width: 70, height: 70, objectFit: "contain", marginBottom: 8 };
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

// page 5 - spending over time
// state
const [sotTimeRange, setSotTimeRange] = useState("SinglePeriod");
const [sotPeriodType, setSotPeriodType] = useState("Month");     
const [sotPeriods, setSotPeriods] = useState([]);                
const [sotCustomRange, setSotCustomRange] = useState([]);        
const [sotVizType, setSotVizType] = useState("Total");           
const [sotSelectedCategories, setSotSelectedCategories] = useState([]);

const sotToYM = (d) =>
  `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}`;

const sotMonthOptions = useMemo(() => {
  const today = new Date();
  const start = new Date(today.getFullYear(), today.getMonth() - 48, 1);
  const end = new Date(today.getFullYear(), today.getMonth(), 1);
  const opts = [];
  for (let d = new Date(end); d >= start; d.setMonth(d.getMonth() - 1)) {
    opts.push({
      value: sotToYM(d),
      label: d.toLocaleString(undefined, { month: "short", year: "numeric" }),
    });
  }
  return opts;
}, []);

const sotYearOptions = useMemo(() => {
  const thisYear = new Date().getFullYear();
  const out = [];
  for (let y = thisYear; y >= thisYear - 10; y--) {
    out.push({ value: String(y), label: String(y) });
  }
  return out;
}, []);


const spendingOverTimeSeries = useMemo(() => {
  return buildSpendingOverTimeSeries(
    transactions,
    categories,
    sotTimeRange,          
    sotPeriodType,         
    sotPeriods,            
    sotCustomRange,        
    sotVizType,            
    sotSelectedCategories  
  );
}, [
  transactions,
  categories,
  sotTimeRange,
  sotPeriodType,
  sotPeriods,
  sotCustomRange,
  sotVizType,
  sotSelectedCategories,
]);

  // page 4 - spending by category
  const [chartType, setChartType] = useState("Pie");
  const [selectedCategories, setSelectedCategories] = useState([]);
  const [selectedTimeRange, setSelectedTimeRange] = useState("SinglePeriod");
  const [selectedPeriod, setSelectedPeriod] = useState("ThisWeek");
  const [customRange, setCustomRange] = useState([]);

  const filteredTransactions = transactions
    .filter((t) => (selectedCategories.length > 0 ? selectedCategories.includes(t.category?.id) : true))
    .filter((t) => {
      const txnDate = new Date(t.date);
      const now = new Date();
      if (selectedTimeRange === "SinglePeriod") {
        switch (selectedPeriod) {
          case "ThisWeek": {
            const startOfWeek = new Date(now);
            startOfWeek.setDate(now.getDate() - now.getDay());
            return txnDate >= startOfWeek && txnDate <= now;
          }
          case "ThisMonth": {
            const startOfMonth = new Date(now.getFullYear(), now.getMonth(), 1);
            return txnDate >= startOfMonth && txnDate <= now;
          }
          case "ThisYear": {
            const startOfYear = new Date(now.getFullYear(), 0, 1);
            return txnDate >= startOfYear && txnDate <= now;
          }
          default:
            return true;
        }
      } else if (selectedTimeRange === "CustomRange" && customRange?.length === 2) {
        const [start, end] = customRange;
        return txnDate >= start && txnDate <= end;
      }
      return true;
    });

  // page 3 - period comparison
  const [timePeriodType, setTimePeriodType] = useState("Month");
  const [comparisonPeriods, setComparisonPeriods] = useState([]);

  // page 2 - budget vs actual
  const toYM = (d) => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}`;
  const today = new Date();
  const defaultEndYM = toYM(today);
  const sixMonthsAgo = new Date(today.getFullYear(), today.getMonth() - 5, 1);
  const defaultStartYM = toYM(sixMonthsAgo);

  const [budgetStartYM, setBudgetStartYM] = useState(defaultStartYM);
  const [budgetEndYM, setBudgetEndYM] = useState(defaultEndYM);

  const monthOptions = useMemo(() => {
    const opts = [];
    const start = new Date(today.getFullYear(), today.getMonth() - 36, 1);
    const end = new Date(today.getFullYear(), today.getMonth() + 12, 1);
    const startTS = start.getTime();
    for (let d = new Date(end); d.getTime() >= startTS; d.setMonth(d.getMonth() - 1)) {
      const ym = toYM(d);
      const label = d.toLocaleString(undefined, { month: "short", year: "numeric" }); // "Sep 2025"
      opts.push({ label, value: ym });
    }
    return opts;
  }, []);

  return (
    <Layout className="subpageLayout">
      <Row justify="space-between" align="middle" className="saving-goals-header">
        <Col>
          <h2 className="saving-goals-title">{pageTitles[page]}</h2>
        </Col>
        <Col>
          {page !== 1 && (
            <button
              onClick={() => setPage(1)}
              style={{
                color: "blue",
                background: "white",
                border: "1px solid #d9d9d9",
                borderRadius: 4,
                padding: "0.25rem 0.75rem",
                cursor: "pointer",
                display: "flex",
                alignItems: "center",
                gap: "0.25rem",
                fontSize: "0.9rem",
              }}
            >
              ← Back
            </button>
          )}
        </Col>
      </Row>

      <Content
        style={{
          padding: "2rem",
          width: "100%",
          minHeight: "100vh",
          background: colorBgContainer,
        }}
      >
        {/* selection page */}
        {page === 1 && (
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
        )}

        {/* page 2 - budget vs actual */}
        {page === 2 && (
          <div
            style={{
              display: "flex",
              flexWrap: "wrap",
              gap: "2rem",
              alignItems: "flex-start",
              justifyContent: "center",
              width: "100%",
              padding: "1rem 0",
            }}
          >
            {/* page 2 - chart */}
            <div style={{ flex: "1 1 65%", minWidth: "400px", maxWidth: "900px" }}>
              {budgetsLoading ? (
                <p>Loading budgets…</p>
              ) : (
                <BudgetVsActual budgets={budgets} transactions={transactions} startYM={budgetStartYM} endYM={budgetEndYM} />
              )}
            </div>

            {/* page 2 - settings */}
            <div
              style={{
                flex: "0 0 300px",
                alignSelf: "flex-start",
                display: "flex",
                flexDirection: "column",
                gap: "1.2rem",
                background: "#ffffff10",
                padding: "1.5rem",
                borderRadius: "12px",
                border: "1px solid rgba(0,0,0,0.1)",
              }}
            >
              <div style={{ display: "flex", gap: "1rem" }}>
                <div style={{ flex: 1 }}>
                  <h4>Start Period</h4>
                  <Select
                    className="truncate-select"
                    placeholder="Start"
                    value={budgetStartYM}
                    onChange={(ym) => {
                      const clampedEnd = clampRangeTo12(ym, budgetEndYM);
                      setBudgetStartYM(ym);
                      setBudgetEndYM(clampedEnd);
                    }}
                    options={monthOptions}
                    optionFilterProp="label"
                    dropdownMatchSelectWidth={true}
                    style={{ width: "100%" }}
                    showSearch
                  />
                </div>

                <div style={{ flex: 1 }}>
                  <h4>End Period</h4>
                  <Select
                    className="truncate-select"
                    placeholder="End"
                    value={budgetEndYM}
                    onChange={(ym) => {
                      const clamped = clampRangeTo12(budgetStartYM, ym);
                      setBudgetEndYM(clamped);
                    }}
                    options={monthOptions}
                    optionFilterProp="label"
                    dropdownMatchSelectWidth={true}
                    style={{ width: "100%" }}
                    showSearch
                  />
                </div>
              </div>

              <small style={{ color: "#888" }}>Max range: 12 months</small>
            </div>
          </div>
        )}

        {/* page 3 - period comparison */}
        {page === 3 && (
          <div
            style={{
              display: "flex",
              flexWrap: "wrap",
              gap: "2rem",
              alignItems: "flex-start",
              justifyContent: "center",
              width: "100%",
              padding: "1rem 0",
            }}
          >
            {/* page 3 - chart */}
            <div style={{ flex: "1 1 65%", minWidth: "400px", maxWidth: "800px" }}>
              {txnsLoading ? (
                <p>Loading transactions...</p>
              ) : transactions.length === 0 ? (
                <p>No transactions found.</p>
              ) : (
                <PeriodComparisonBarChart
                  data={getComparisonData(
                    selectedCategories.length > 0 ? transactions.filter((t) => selectedCategories.includes(t.category?.id)) : transactions,
                    categories,
                    timePeriodType,
                    comparisonPeriods
                  )}
                />
              )}
            </div>

            {/* page 3 - settings */}
            <div
              style={{
                flex: "0 0 300px",
                alignSelf: "flex-start",
                display: "flex",
                flexDirection: "column",
                gap: "1.2rem",
                background: "#ffffff10",
                padding: "1.5rem",
                borderRadius: "12px",
                border: "1px solid rgba(0,0,0,0.1)",
              }}
            >
              <div>
                <h4>Time Period Type</h4>
                <Segmented
                  options={["Month", "Year"]}
                  value={timePeriodType}
                  onChange={(val) => {
                    setTimePeriodType(val);
                    setComparisonPeriods([]);
                  }}
                  block
                />
              </div>

              <div style={{ display: "flex", gap: "1rem" }}>
                <div style={{ flex: 1 }}>
                  <h4>Period 1</h4>
                  <Select
                    className="truncate-select"
                    placeholder="Select"
                    value={comparisonPeriods[0]}
                    onChange={(val) => setComparisonPeriods((prev) => [val, prev?.[1]])}
                    options={generatePeriods(timePeriodType)}
                    optionFilterProp="label"
                    dropdownMatchSelectWidth={true}
                    style={{ width: "100%" }}
                    showSearch
                  />
                </div>

                <div style={{ flex: 1 }}>
                  <h4>Period 2</h4>
                  <Select
                    className="truncate-select"
                    placeholder="Select"
                    value={comparisonPeriods[1]}
                    onChange={(val) => setComparisonPeriods((prev) => [prev?.[0], val])}
                    options={generatePeriods(timePeriodType)}
                    optionFilterProp="label"
                    dropdownMatchSelectWidth={true}
                    style={{ width: "100%" }}
                    showSearch
                  />
                </div>
              </div>

              <div>
                <h4>Categories</h4>
                <Select
                  className="truncate-select"
                  mode="multiple"
                  placeholder="All categories"
                  value={selectedCategories}
                  onChange={setSelectedCategories}
                  options={categories.map((c) => ({
                    value: c.id,
                    label: (
                      <div style={{ display: "flex", alignItems: "center", gap: "0.5rem" }}>
                        <span>{c.icon || "📦"}</span>
                        <span>{c.name}</span>
                      </div>
                    ),
                  }))}
                  optionFilterProp="label"
                  dropdownMatchSelectWidth={true}
                  style={{ width: "100%" }}
                />
              </div>
            </div>
          </div>
        )}

        {/* page 4 - spending by category */}
        {page === 4 && (
          <div
            style={{
              display: "flex",
              flexWrap: "wrap",
              gap: "2rem",
              alignItems: "flex-start",
              justifyContent: "center",
              width: "100%",
              padding: "1rem 0",
            }}
          >
            {/* page 4 - chart */}
            <div style={{ flex: "1 1 65%", minWidth: "400px" }}>
              {txnsLoading ? (
                <p>Loading transactions...</p>
              ) : transactions.length === 0 ? (
                <p>No transactions found.</p>
              ) : chartType === "Pie" ? (
                <SpendingByCategoryPieChart transactions={filteredTransactions} categories={categories || []} />
              ) : (
                <SpendingByCategoryBarChart transactions={filteredTransactions} categories={categories || []} />
              )}
            </div>

            {/* page 4 - settings */}
            <div
              style={{
                flex: "0 0 300px",
                alignSelf: "flex-start",
                display: "flex",
                flexDirection: "column",
                gap: "1.2rem",
                background: "#ffffff10",
                padding: "1.5rem",
                borderRadius: "12px",
                border: "1px solid rgba(0,0,0,0.1)",
              }}
            >
              <div>
                <h4>Chart Type</h4>
                <Segmented
                  options={[
                    { label: "🍩 Pie", value: "Pie" },
                    { label: "📊 Bar", value: "Bar" },
                  ]}
                  value={chartType}
                  onChange={setChartType}
                  size="middle"
                  block
                  style={{ width: "100%" }}
                />
              </div>

              <div>
                <h4>Time Range</h4>
                <Select
                  className="truncate-select"
                  value={selectedTimeRange}
                  onChange={setSelectedTimeRange}
                  options={[
                    { label: "Single Period", value: "SinglePeriod" },
                    { label: "Custom Range", value: "CustomRange" },
                  ]}
                  dropdownMatchSelectWidth={true}
                  style={{ width: "100%" }}
                />
              </div>

              {selectedTimeRange === "SinglePeriod" ? (
                <div>
                  <h4>Time Period</h4>
                  <Select
                    className="truncate-select"
                    value={selectedPeriod}
                    onChange={setSelectedPeriod}
                    options={[
                      { label: "This Week", value: "ThisWeek" },
                      { label: "This Month", value: "ThisMonth" },
                      { label: "This Year", value: "ThisYear" },
                    ]}
                    dropdownMatchSelectWidth={true}
                    style={{ width: "100%" }}
                  />
                </div>
              ) : (
                <div>
                  <h4>Custom Date Range</h4>
                  <DatePicker.RangePicker
                    style={{ width: "100%" }}
                    allowClear
                    onChange={(dates) => {
                        if (!dates || dates.length !== 2) {
                        setCustomRange([]);
                        return;
                        }
                        const [start, end] = dates;
                        setCustomRange([start.toDate(), end.toDate()]);
                    }}
                  />

                </div>
              )}

              <div>
                <h4>Categories</h4>
                <Select
                  className="truncate-select"
                  mode="multiple"
                  placeholder="Select All"
                  value={selectedCategories}
                  onChange={setSelectedCategories}
                  options={categories.map((c) => ({
                    value: c.id,
                    label: (
                      <div style={{ display: "flex", alignItems: "center", gap: "0.5rem" }}>
                        <span>{c.icon || "📦"}</span>
                        <span>{c.name}</span>
                      </div>
                    ),
                  }))}
                  optionFilterProp="label"
                  dropdownMatchSelectWidth={true}
                  style={{ width: "100%" }}
                />
              </div>
            </div>
          </div>
        )}

        {/* page 5 - spending over time */}
        {page === 5 && (
        <div
            style={{
            display: "flex",
            flexWrap: "wrap",
            gap: "2rem",
            alignItems: "flex-start",
            justifyContent: "center",
            width: "100%",
            padding: "1rem 0",
            }}
        >
            {/* page 5 - chart */}
            <div style={{ flex: "1 1 65%", minWidth: "400px", maxWidth: "1000px" }}>
            {txnsLoading ? (
                <p>Loading transactions...</p>
            ) : transactions.length === 0 ? (
                <p style={{ textAlign: "center", color: "#999" }}>No transactions found.</p>
            ) : (
                <SpendingOverTime
                data={spendingOverTimeSeries}
                xMode={
                    sotTimeRange === "CustomRange"
                    ? "time"
                    : sotPeriodType === "Month"
                    ? "dayOfMonth"
                    : "monthOfYear"
                }
                xTitle={
                    sotTimeRange === "CustomRange"
                    ? "Date"
                    : sotPeriodType === "Month"
                    ? "Day of Month"
                    : "Month"
                }
                />

            )}
            </div>

            {/* page 5 - settings */}
            <div
            style={{
                flex: "0 0 300px",
                alignSelf: "flex-start",
                display: "flex",
                flexDirection: "column",
                gap: "1.2rem",
                background: "#ffffff10",
                padding: "1.5rem",
                borderRadius: "12px",
                border: "1px solid rgba(0,0,0,0.1)",
            }}
            >
            <div>
                <h4>Time Range</h4>
                <Segmented
                options={["SinglePeriod", "CustomRange"]}
                value={sotTimeRange}
                onChange={(val) => {
                    setSotTimeRange(val);
                    if (val === "SinglePeriod") setSotCustomRange([]);
                    if (val === "CustomRange") setSotPeriods([]);
                }}
                block
                />
            </div>

            {sotTimeRange === "SinglePeriod" ? (
                <>
                <div>
                    <h4>Period Type</h4>
                    <Segmented
                    options={["Month", "Year"]}
                    value={sotPeriodType}
                    onChange={(val) => {
                        setSotPeriodType(val);
                        setSotPeriods([]);
                    }}
                    block
                    />
                </div>

                <div>
                    <h4>{sotPeriodType === "Month" ? "Months" : "Years"}</h4>
                    <Select
                    className="truncate-select"
                    mode="multiple"
                    placeholder={sotPeriodType === "Month" ? "Select months" : "Select years"}
                    value={sotPeriods}
                    onChange={setSotPeriods}
                    options={sotPeriodType === "Month" ? sotMonthOptions : sotYearOptions}
                    optionFilterProp="label"
                    dropdownMatchSelectWidth
                    style={{ width: "100%" }}
                    showSearch
                    />
                    <small style={{ color: "#888" }}>
                    {sotPeriodType === "Month"
                        ? "Pick multiple months to compare (one line per month)"
                        : "Pick multiple years to compare (one line per year)"}
                    </small>
                </div>
                </>
            ) : (
                <div>
                <h4>Custom Date Range</h4>
                <DatePicker.RangePicker
                    style={{ width: "100%" }}
                    allowClear
                    onChange={(vals) => {
                    if (!vals || vals.length !== 2) return setSotCustomRange([]);
                    const [s, e] = vals;
                    const start = s?.toDate ? s.toDate() : new Date(s);
                    const end   = e?.toDate ? e.toDate() : new Date(e);
                    setSotCustomRange([start, end]);
                    }}
                />
                <small style={{ color: "#888" }}>
                    Daily granularity for short ranges, monthly for longer ones.
                </small>
                </div>
            )}

            <div>
                <h4>Visualization</h4>
                <Segmented
                options={["Total", "Category"]}
                value={sotVizType}
                onChange={setSotVizType}
                block
                />
            </div>

            {sotVizType === "Category" && (
                <div>
                <h4>Categories</h4>
                <Select
                    className="truncate-select"
                    mode="multiple"
                    placeholder="All categories"
                    value={sotSelectedCategories}
                    onChange={setSotSelectedCategories}
                    options={(categories || []).map((c) => ({
                    value: c.id,
                    label: (
                        <div style={{ display: "flex", alignItems: "center", gap: "0.5rem" }}>
                        <span>{c.icon || "📦"}</span>
                        <span>{c.name}</span>
                        </div>
                    ),
                    }))}
                    optionFilterProp="label"
                    dropdownMatchSelectWidth
                    style={{ width: "100%" }}
                    showSearch
                />
                <small style={{ color: "#888" }}>Leave empty to include all categories.</small>
                </div>
            )}
            </div>
        </div>
        )}
      </Content>
    </Layout>
  );
}
