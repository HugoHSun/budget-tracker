import React from "react";
import { Card, Col, List, Row, Typography } from "antd";
import dayjs from "dayjs";
import BudgetItemCard from "./BudgetItemCard";
import { MonthlyBudgetRes, Budget } from "@/api/types";
import { useTransactionsQuery } from "@/queries/useTransactionsQuery";

const { Text } = Typography;

type Props = {
  monthlyBudget: MonthlyBudgetRes;
  onEdit: (yearMonth: string, id: number, budget: Budget ) => void;
  onDelete: (id: number) => void;
};

export default function BudgetList({ monthlyBudget, onEdit, onDelete }: Props) {
  if (!monthlyBudget) return <Text type="secondary"> No budget set for this month</Text>;
  const { yearMonth, totalBudget, categoryBudgetsList } = monthlyBudget;
  const { data: transactions = [] } = useTransactionsQuery();
  const selectedMonthDate = new Date(`${yearMonth}-01`);

  const monthlyExpenses = transactions?.filter(txn => {
    const txnDate = new Date(txn.date);
    return txnDate.getMonth() === selectedMonthDate.getMonth() && txnDate.getFullYear() === selectedMonthDate.getFullYear();
  });

  const data = [];
  if (totalBudget) {
    const totalSpent = monthlyExpenses.reduce((sum, txn) => sum + txn.amount, 0);
    totalBudget.alerts.sort((a,b) => a-b);
    data.push({ 
      label: "Total", 
      plannedAmount: totalBudget.plannedAmount, 
      spent: totalSpent, 
      id: totalBudget.id, 
      alerts: totalBudget.alerts, 
      yearMonth: yearMonth, 
      categoryId: null 
    });
  }

  if (categoryBudgetsList && categoryBudgetsList.length > 0) {
    categoryBudgetsList.forEach((cb) => {
      const categoryExpense = monthlyExpenses
        .filter((txn) => txn.category.id === cb.category.id)
        .reduce((sum, txn) => sum + txn.amount, 0);
      cb.alerts.sort((a,b) => a-b);
      data.push({
        label: cb.category.name,
        spent: categoryExpense,
        plannedAmount: cb.plannedAmount,
        id: cb.id,
        alerts: cb.alerts,
        yearMonth: yearMonth,
        categoryId: cb.category.id
      });
    });
  }
  data.sort((a,b) => {
    if (a.categoryId === null && b.categoryId !== null) {
      return -1;
    }
    if (a.categoryId !== null && b.ctaegoryId === null) {
      return 1;
    }
    if (a.categoryId !== null && b.categoryId !== null ){
      return a.label.localeCompare(b.label);
    }

    return 0;
  })

  return (

    <List
      itemLayout="vertical"
      dataSource={data}
      pagination={{
        pageSize: 5
      }}
      renderItem={(b) => (
        <BudgetItemCard
          yearMonth={yearMonth}
          budget={b}
          onEdit={onEdit}
          onDelete={onDelete}
        />
      )}
    />
  );
}
