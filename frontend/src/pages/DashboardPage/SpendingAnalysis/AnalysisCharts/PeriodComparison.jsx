import React from "react";
import { Column } from "@ant-design/charts";

export function generatePeriods(type) {
  const now = new Date();

  if (type === "Year") {
    return Array.from({ length: 5 }, (_, i) => {
      const year = now.getFullYear() - i;
      return { label: year.toString(), value: year.toString() };
    });
  }

  return Array.from({ length: 12 }, (_, i) => {
    const date = new Date(now.getFullYear(), now.getMonth() - i, 1);
    const label = date.toLocaleString(undefined, { month: "short", year: "numeric" });
    const value = `${date.getFullYear()}-${date.getMonth() + 1}`;
    return { label, value };
  });
}

export function getComparisonData(transactions, categories, type, comparisonPeriods) {
  if (!comparisonPeriods || comparisonPeriods.length < 2 || !comparisonPeriods[0] || !comparisonPeriods[1]) {
    return [];
  }

  const [period1, period2] = comparisonPeriods;

  const filterByPeriod = (txn, period) => {
    if (!period) return false;
    const date = new Date(txn.date);

    if (type === "Year") {
      return date.getFullYear().toString() === period;
    }

    const [year, month] = period.split("-");
    return (
      date.getFullYear().toString() === year &&
      String(date.getMonth() + 1).padStart(2, "0") === String(month).padStart(2, "0")
    );
  };

  const result = [];
  categories.forEach((category) => {
    const total1 = transactions
      .filter((t) => t.category?.id === category.id && filterByPeriod(t, period1))
      .reduce((sum, t) => sum + t.amount, 0);

    const total2 = transactions
      .filter((t) => t.category?.id === category.id && filterByPeriod(t, period2))
      .reduce((sum, t) => sum + t.amount, 0);

    if (total1 > 0 || total2 > 0) {
      result.push(
        { category: category.name, period: period1, spent: total1 },
        { category: category.name, period: period2, spent: total2 }
      );
    }
  });

  return result;
}

export default function PeriodComparisonBarChart({ data }) {
  if (!data || data.length === 0) {
    return (
      <div style={{ textAlign: "center", padding: "2rem", color: "#999" }}>
        Select a period or range to display data.
      </div>
    );
  }

  const config = {
    data,
    xField: "category",
    yField: "spent",
    isGroup: true,
    seriesField: "period",
    colorField: "period",
    legend: { position: "top" },
    columnStyle: { radius: [6, 6, 0, 0] },
    xAxis: {
      title: { text: "Category", style: { fontSize: 14, fontWeight: 500 } },
      label: { autoRotate: true },
    },
    yAxis: {
      title: { text: "Amount Spent ($)", style: { fontSize: 14, fontWeight: 500 } },
      label: {
        formatter: (v) => `$${Number(v).toLocaleString()}`,
      },
    },
    tooltip: {
      formatter: (datum) => ({
        name: `${datum.period}`,
        value: `$${datum.spent.toFixed(2)}`,
      }),
    },
    padding: [24, 24, 48, 56],
    interactions: [{ type: "element-active" }],
  };

  return <Column {...config} />;
}
