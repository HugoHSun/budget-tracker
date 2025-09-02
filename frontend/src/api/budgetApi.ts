import type { MonthlyBudgetSummary, Budget } from "@/types/budget";

export const KEY = "monthlyBudgets";

function read(): MonthlyBudgetSummary[] {
  try { return JSON.parse(localStorage.getItem(KEY) || "[]"); }
  catch {
    console.error("Failed to parse budget data from localStorage");
    return [];
  }
}

export function write(all: MonthlyBudgetSummary[]) {
  localStorage.setItem(KEY, JSON.stringify(all));
}

export const budgetApi = {
  list(): MonthlyBudgetSummary[] {
    return read().sort((a,b)=> b.yearMonth.localeCompare(a.yearMonth));
    },

  getByMonth(month: string): MonthlyBudgetSummary {
    return read().find(s => s.yearMonth === month);
    },

  upsertBudget(month: string, budget: Budget) {
    const allSummaries = read();
    let monthlySummary = allSummaries.find(x => x.yearMonth === month);

    if (!monthlySummary) {
      monthlySummary = { yearMonth: month, budgets: [] };
      allSummaries.push(monthlySummary);
    }

    // enforce uniqueness: only one total budget allowed per month and only one category budget per category allowed
    if (budget.kind === 'total') {
      monthlySummary.budgets = monthlySummary.budgets.filter(b => b.kind !== 'total');
    } else if (budget.kind === 'category') {
      monthlySummary.budgets = monthlySummary.budgets.filter(b => !(b.kind === 'category' && b.categoryId === budget.categoryId));
    }

    monthlySummary.budgets.push(budget);
    write(allSummaries);
    return monthlySummary;
  },

  deleteBudget(month: string, id: string) {
    const all = read();
    const s = all.find(x => x.yearMonth === month);
    if (s) {
      s.budgets = s.budgets.filter(b => b.id !== id);
      write(all);
    }
  },
};
