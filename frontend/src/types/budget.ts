export interface BudgetBase {
  id: string;
  yearMonth: string; // Format: 'YYYY-MM'
  plannedAmount: number;
  spentAmount: number;
  alerts: number[]; // Alert thresholds as percentages (e.g., [50, 75, 90]
  notificationsEnabled: boolean;
}

export interface TotalBudget extends BudgetBase {
  kind: 'total';
}

export interface CategoryBudget extends BudgetBase {
  kind: 'category';
  categoryId: string;
  categoryName: string;
}

export type Budget = TotalBudget | CategoryBudget;

export interface MonthlyBudgetSummary {
  yearMonth: string; // Format: 'YYYY-MM'
  budgets: Budget[];
}
