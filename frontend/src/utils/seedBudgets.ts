import type { MonthlyBudgetSummary } from "@/types/budget";
import { KEY, write } from "@/api/budgetApi";

export function seedBudgets() {
  const existing = localStorage.getItem(KEY);
  if (existing) return; // don't overwrite

  const mockData: MonthlyBudgetSummary[] = [
    {
      yearMonth: "2025-09",
      budgets: [
        {
          id: "b1",
          yearMonth: "2025-09",
          kind: "total",
          plannedAmount: 3000,
          spentAmount: 1200,
          alerts: [50, 75, 90],
          notificationsEnabled: true,
        },
        {
          id: "c1",
          yearMonth: "2025-09",
          kind: "category",
          categoryId: "food",
          categoryName: "Food",
          plannedAmount: 800,
          spentAmount: 450,
          alerts: [50, 75],
          notificationsEnabled: true,
        },
        {
          id: "c2",
          yearMonth: "2025-09",
          kind: "category",
          categoryId: "transport",
          categoryName: "Transport",
          plannedAmount: 300,
          spentAmount: 120,
          alerts: [50, 90],
          notificationsEnabled: false,
        },
      ],
    },
    {
      yearMonth: "2025-08",
      budgets: [
        {
          id: "b2",
          yearMonth: "2025-08",
          kind: "total",
          plannedAmount: 2800,
          spentAmount: 2800,
          alerts: [50, 75, 90],
          notificationsEnabled: true,
        },
      ],
    },
  ];

  write(mockData);
  console.log("Mock budgets seeded");
}
