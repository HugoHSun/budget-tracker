import React from "react";
import { Line as AntdLine } from "@ant-design/charts";

export default function SpendingOverTime({ data = [], xMode = "time", xTitle }) {
  const hasData = Array.isArray(data) && data.length > 0;

  if (!hasData) {
    return (
      <div style={{ textAlign: "center", padding: "2rem", color: "#999" }}>
        Select a period or range to display data.
      </div>
    );
  }

  const isTime = xMode === "time";
  const xField = isTime ? "date" : "x";

  const config = {
    data,
    xField,
    yField: "value",
    seriesField: "series",
    colorField: "series",
    smooth: true,
    legend: { position: "top" },
    appendPadding: 8,
    animation: { appear: { animation: "path-in" } },
    tooltip: {
      showMarkers: true,
      formatter: (datum) => ({
        name: datum.series,
        value: `$${Number(datum.value || 0).toFixed(2)}`,
      }),
    },
    xAxis: isTime
      ? {
          type: "time",
          label: { autoRotate: true },
          title: xTitle ? { text: xTitle } : null,
        }
      : xMode === "monthOfYear"
      ? {
          type: "linear",
          min: 1,
          max: 12,
          label: {
            formatter: (val) =>
              ["Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"][
                Math.max(1, Math.min(12, Math.round(val))) - 1
              ],
          },
          title: { text: xTitle || "Month" },
        }
      : {
          // dayOfMonth
          type: "linear",
          min: 1,
          max: 31,
          ticks: [5, 10, 15, 20, 25, 30],
          label: { formatter: (val) => String(Math.round(val)) },
          title: { text: xTitle || "Day of Month" },
        },
    yAxis: {
      title: { text: "Amount ($)" },
    },
  };

  return <AntdLine {...config} />;
}

const startOfMonth = (date) => new Date(date.getFullYear(), date.getMonth(), 1);
const endOfMonth = (date) => new Date(date.getFullYear(), date.getMonth() + 1, 0, 23, 59, 59, 999);
const startOfYear = (date) => new Date(date.getFullYear(), 0, 1);
const endOfYear = (date) => new Date(date.getFullYear(), 11, 31, 23, 59, 59, 999);
const within = (d, from, to) => d >= from && d <= to;
const daysInMonth = (year, month1to12) => new Date(year, month1to12, 0).getDate();

const sumForDay = (txns, y, m1to12, d1to31, catIds) => {
  let sum = 0;
  for (const t of txns) {
    const td = new Date(t.date);
    const cid = Number(t.category?.id);
    if (
      td.getFullYear() === y &&
      td.getMonth() + 1 === m1to12 &&
      td.getDate() === d1to31 &&
      (!catIds || catIds.includes(cid))
    ) {
      sum += t.amount;
    }
  }
  return sum;
};

const sumForMonth = (txns, y, m1to12, catIds) => {
  const from = new Date(y, m1to12 - 1, 1);
  const to = new Date(y, m1to12, 0, 23, 59, 59, 999);
  let sum = 0;
  for (const t of txns) {
    const td = new Date(t.date);
    const cid = Number(t.category?.id);
    if (within(td, from, to) && (!catIds || catIds.includes(cid))) {
      sum += t.amount;
    }
  }
  return sum;
};

const enumerateDays = (from, to) => {
  const out = [];
  const d = new Date(from.getFullYear(), from.getMonth(), from.getDate());
  while (d <= to) {
    out.push(new Date(d));
    d.setDate(d.getDate() + 1);
  }
  return out;
};

const enumerateMonths = (from, to) => {
  const out = [];
  const d = new Date(from.getFullYear(), from.getMonth(), 1);
  const last = new Date(to.getFullYear(), to.getMonth(), 1);
  while (d <= last) {
    out.push(new Date(d));
    d.setMonth(d.getMonth() + 1);
  }
  return out;
};

const decideGranularity = (from, to) => {
  const days = Math.ceil((to.getTime() - from.getTime()) / (1000 * 60 * 60 * 24));
  return days <= 92 ? "daily" : "monthly";
};

const bucketDaily = (txns, from, to, categoryIds) => {
  const days = enumerateDays(from, to);
  const map = new Map(days.map((d) => [d.toDateString(), 0]));
  for (const t of txns) {
    const td = new Date(t.date);
    const cid = Number(t.category?.id);
    if (within(td, from, to) && (!categoryIds || categoryIds.includes(cid))) {
      const key = new Date(td.getFullYear(), td.getMonth(), td.getDate()).toDateString();
      map.set(key, (map.get(key) || 0) + t.amount);
    }
  }
  return Array.from(map.entries()).map(([key, val]) => ({ date: new Date(key), y: +val }));
};

const bucketMonthly = (txns, from, to, categoryIds) => {
  const months = enumerateMonths(startOfMonth(from), startOfMonth(to));
  const mkKey = (d) => `${d.getFullYear()}-${d.getMonth()}`;
  const map = new Map(months.map((d) => [mkKey(d), 0]));
  for (const t of txns) {
    const td = new Date(t.date);
    const cid = Number(t.category?.id);
    if (within(td, from, to) && (!categoryIds || categoryIds.includes(cid))) {
      const key = mkKey(startOfMonth(td));
      map.set(key, (map.get(key) || 0) + t.amount);
    }
  }
  return Array.from(map.keys()).map((k) => {
    const [y, m] = k.split("-").map(Number);
    const d = new Date(y, m, 1);
    return { date: d, y: +map.get(k) };
  });
};

export function buildSpendingOverTimeSeries(
  transactions,
  categories,
  timeRange,          
  periodType,         
  periods,            
  customRange,        
  vizType,            
  selectedCategories  
) {
  if (!transactions?.length) return [];

  const monthLabel = (y, m1to12) =>
    new Date(y, m1to12 - 1, 1).toLocaleString(undefined, { month: "short", year: "numeric" });

  // month view
  const buildMonth_Total = () => {
    const rows = [];
    for (const ym of periods) {
      const [y, m] = ym.split("-").map(Number);
      const dim = daysInMonth(y, m);
      let running = 0;
      const seriesName = monthLabel(y, m);
      for (let day = 1; day <= dim; day++) {
        running += sumForDay(transactions, y, m, day, null);
        rows.push({ x: day, value: running, series: seriesName });
      }
    }
    return rows;
  };

  const buildMonth_ByCategory = () => {
    const rows = [];
    const catIds = selectedCategories?.length
      ? selectedCategories.map(Number)
      : categories.map((c) => Number(c.id));
    for (const ym of periods) {
      const [y, m] = ym.split("-").map(Number);
      const dim = daysInMonth(y, m);
      const periodLabel = monthLabel(y, m);
      for (const cid of catIds) {
        let running = 0;
        const cat = categories.find((c) => Number(c.id) === Number(cid));
        const seriesName = `${cat?.name || "Uncategorized"} (${periodLabel})`;
        for (let day = 1; day <= dim; day++) {
          running += sumForDay(transactions, y, m, day, [Number(cid)]);
          rows.push({ x: day, value: running, series: seriesName });
        }
      }
    }
    return rows;
  };

  // year view
  const buildYear_Total = () => {
    const rows = [];
    for (const yStr of periods) {
      const y = Number(yStr);
      let running = 0;
      for (let m = 1; m <= 12; m++) {
        running += sumForMonth(transactions, y, m, null);
        rows.push({ x: m, value: running, series: String(y) });
      }
    }
    return rows;
  };

  const buildYear_ByCategory = () => {
    const rows = [];
    const catIds = selectedCategories?.length
      ? selectedCategories.map(Number)
      : categories.map((c) => Number(c.id));
    for (const yStr of periods) {
      const y = Number(yStr);
      for (const cid of catIds) {
        let running = 0;
        const cat = categories.find((c) => Number(c.id) === Number(cid));
        const seriesName = `${cat?.name || "Uncategorized"} (${y})`;
        for (let m = 1; m <= 12; m++) {
          running += sumForMonth(transactions, y, m, [Number(cid)]);
          rows.push({ x: m, value: running, series: seriesName });
        }
      }
    }
    return rows;
  };

  // custom view
  const buildRange_Total = () => {
    const [from, to] = customRange || [];
    if (!from || !to) return [];
    const gran = decideGranularity(from, to);
    const pts = gran === "daily"
      ? bucketDaily(transactions, from, to)
      : bucketMonthly(transactions, from, to);
    pts.sort((a, b) => a.date - b.date);
    const label = `${from.toLocaleDateString()} — ${to.toLocaleDateString()}`;
    let running = 0;
    return pts.map(({ date, y }) => {
      running += y;
      return { date, value: running, series: label };
    });
  };

  const buildRange_ByCategory = () => {
    const [from, to] = customRange || [];
    if (!from || !to) return [];
    const gran = decideGranularity(from, to);
    const catIds = selectedCategories?.length
      ? selectedCategories.map(Number)
      : categories.map((c) => Number(c.id));
    const rows = [];
    for (const cid of catIds) {
      const cat = categories.find((c) => Number(c.id) === Number(cid));
      const seriesName = cat?.name || "Uncategorized";
      const pts = gran === "daily"
        ? bucketDaily(transactions, from, to, [Number(cid)])
        : bucketMonthly(transactions, from, to, [Number(cid)]);
      pts.sort((a, b) => a.date - b.date);
      let running = 0;
      for (const { date, y } of pts) {
        running += y;
        rows.push({ date, value: running, series: seriesName });
      }
    }
    return rows;
  };

  if (timeRange === "SinglePeriod") {
    if (!periods?.length) return [];
    if (periodType === "Month") {
      return vizType === "Total" ? buildMonth_Total() : buildMonth_ByCategory();
    }
    return vizType === "Total" ? buildYear_Total() : buildYear_ByCategory();
  }

  if (!customRange || customRange.length !== 2) return [];
  return vizType === "Total" ? buildRange_Total() : buildRange_ByCategory();
}
