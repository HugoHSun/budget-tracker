import React from "react";

import { Pie, Column } from "@ant-design/charts";

export const SpendingByCategoryBarChart = ({ transactions, categories }) => {
  if (!transactions || !categories) return null;

  const categoryTotals = categories.reduce((acc, c) => {
    acc[c.id] = 0;
    return acc;
  }, {});

  transactions.forEach((txn) => {
    if (txn?.category?.id && categoryTotals.hasOwnProperty(txn.category.id)) {
      categoryTotals[txn.category.id] += txn.amount;
    }
  });

  const spending = Object.keys(categoryTotals).map((key) => {
    const category = categories.find((c) => c.id === Number(key));
    return {
      category: category?.name || "Uncategorized",
      spent: categoryTotals[key],
    };
  });

  const filteredSpending = spending.filter((d) => d.spent > 0);
  if (filteredSpending.length === 0) {
    return (
      <div style={{ textAlign: "center", padding: "2rem", color: "#999" }}>
        No data to display
      </div>
    );
  }

  const config = {
    data: filteredSpending,
    xField: "category",
    yField: "spent",
    colorField: "category",
    axis: {
      x: { title: "Category", labelFontSize: 12 },
      y: { title: "Amount ($)", labelFontSize: 12 },
    },
    tooltip: {
      items: [
        {
          channel: 'y',
          valueFormatter: (v) => `$${v}`
        }
      ]
    },
    interactions: [{ type: "element-active" }],
    appendPadding: 10,
    label: false
  };

  return <Column {...config} />;
};


export const SpendingByCategoryPieChart = ({ transactions, categories }) => {
  if (!transactions || !categories) return null;

  const categoryTotals = categories.reduce((acc, c) => {
    acc[c.id] = 0;
    return acc;
  }, {});

  transactions.forEach((txn) => {
    if (txn?.category?.id && categoryTotals.hasOwnProperty(txn.category.id)) {
      categoryTotals[txn.category.id] += txn.amount;
    }
  });

  const spending = Object.keys(categoryTotals).map((key) => {
    const category = categories.find((c) => c.id === Number(key));
    return {
      category: category?.name || "Uncategorized",
      spent: categoryTotals[key],
    };
  });

  const filteredSpending = spending.filter((d) => d.spent > 0);
  if (filteredSpending.length === 0) {
    return (
      <div style={{ textAlign: "center", padding: "2rem", color: "#999" }}>
        No data to display
      </div>
    );
  }

  const config = {
    data: filteredSpending,
    angleField: "spent",
    colorField: "category",
    radius: 0.9,
    innerRadius: 0.6,
    tooltip: {
      title: datum => datum.category,
      items: [
        datum => ({
          name: datum.category,
          value: `$${datum.spent}`,
        })
      ]
    },
    legend: {
      position: "right",
      layout: "vertical",
    },
    interactions: [{ type: "element-active" }],
    appendPadding: 8,
  };

  return <Pie {...config} />;
};