import React, { useMemo } from "react";
import { Column } from "@ant-design/charts";
import { filterExpensesByYearMonth } from "@/utils/filterTransactions";

export const ymToLabel = (ym) => {
  const [y, m] = String(ym).split("-").map(Number);
  const d = new Date(y, (m || 1) - 1, 1);
  return d.toLocaleString(undefined, { month: "short", year: "numeric" });
};

export const addMonths = (ym, delta) => {
  const [y, m] = String(ym).split("-").map(Number);
  const dt = new Date(y, (m || 1) - 1 + delta, 1);
  const yy = dt.getFullYear();
  const mm = String(dt.getMonth() + 1).padStart(2, "0");
  return `${yy}-${mm}`;
};

export const enumerateMonths = (startYM, endYM) => {
  const out = [];
  let cur = startYM;
  out.push(cur);
  while (cur !== endYM) {
    cur = addMonths(cur, 1);
    out.push(cur);
  }
  return out;
};

export const clampRangeTo12 = (startYM, endYM) => {
  let count = 1;
  let cur = startYM;
  while (cur !== endYM && count <= 60) {
    cur = addMonths(cur, 1);
    count++;
  }
  return count > 12 ? addMonths(startYM, 11) : endYM;
};

// ✅ NEW: Raw budget vs total spent
export function buildBudgetVsActualData(budgets, transactions, months) {
  const budgetMap = new Map();
  (budgets || []).forEach((b) => {
    if (b?.yearMonth) {
      budgetMap.set(b.yearMonth, b?.totalBudget?.plannedAmount ?? 0);
    }
  });

  const rows = [];
  months.forEach((ym) => {
    const planned = budgetMap.get(ym) ?? 0;
    const monthTxns = filterExpensesByYearMonth(transactions || [], ym);
    const spent = monthTxns.reduce((s, t) => s + (t?.amount || 0), 0);

    rows.push({ month: ymToLabel(ym), type: "Budget", amount: planned });
    rows.push({ month: ymToLabel(ym), type: "Spent", amount: spent });
  });

  return rows;
}

export default function BudgetVsActual({ budgets, transactions, startYM, endYM }) {
  const months = useMemo(() => enumerateMonths(startYM, endYM), [startYM, endYM]);
  const data = useMemo(
    () => buildBudgetVsActualData(budgets, transactions, months),
    [budgets, transactions, months]
  );

  const config = {
    data,
    xField: "month",
    yField: "amount",
    seriesField: "type",
    colorField: "type",
    isGroup: true,
    legend: { position: "top" },
    columnStyle: { radius: [6, 6, 0, 0] },
    tooltip: {
      fields: ["type", "amount"],
      formatter: (d) => ({
        name: d.type,
        value: `$${(d.amount || 0).toFixed(2)}`
      })
    },
    padding: [24, 24, 48, 56],
  };

  return <Column {...config} />;
}
