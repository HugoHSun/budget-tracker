export type ID = number;

export interface UserRes {
  id: ID;
  email: string;
  firstName: string;
  lastName: string;
  name: string;
  roles: string[];
}

export interface RegisterReq {
  email: string;
  firstName: string;  // 1..60
  lastName: string;   // 1..60
  password: string;   // 6..100
}

export interface RegisterRes {
  user: UserRes;
}

export interface LoginReq {
  email: string;
  password: string;
}

export interface LoginRes {
  accessToken: string;
  user: UserRes;
}

export interface RefreshRes {
  accessToken: string;
}

export interface ErrorRes {
  error: string;
  message: string;
}

export interface GoalThresholdsRes {
  thresholds: number[];
}

export interface UpdateGoalThresholdsReq {
  thresholds: number[];
}

export interface CategoryCreateReq {
  name: string;
  icon?: string;
}

export interface CategoryRes {
  id: ID;
  name: string;
  icon: string;
  preset: boolean;
  isActive: boolean;
}

export interface CreateOrUpdateBudgetReq {
  categoryId?: ID; // Omit for total budget
  plannedAmount: number;
  yearMonth: string; // Format: 'YYYY-MM'
  alerts: number[]; // Alert thresholds as percentages (e.g., [50, 75, 90]
}

export interface BudgetCheckResponse {
  exists: boolean;
  existingBudgetId?: ID; // Present if exists=true
  existingPlannedAmount?: number; // Present if exists=true
  existingAlerts?: number[]; // Present if exists=true
}

export interface CategoryBudgetRes {
  id: ID;
  category: CategoryRes;
  plannedAmount: number;
  alerts: number[];
}

export interface TotalBudgetRes {
  id: ID;
  plannedAmount: number;
  alerts: number[];
}

export interface MonthlyBudgetRes {
  yearMonth: string; // Format: 'YYYY-MM'
  totalBudget: TotalBudgetRes | null;
  categoryBudgetsList: CategoryBudgetRes[];
}

export type Budget = TotalBudgetRes | CategoryBudgetRes;
