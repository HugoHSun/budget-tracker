import { Column } from "@ant-design/charts";
import React, { useEffect, useMemo, useState } from "react";
import { MonthlyBudgetRes} from "@/api/types";
import { useTransactionsQuery } from "@/queries/useTransactionsQuery";
import { filterExpensesByYearMonth } from "@/utils/filterTransactions";
type Props = {
  monthlyBudget: MonthlyBudgetRes
}

export const BudgetSpentComparisonChart = ({monthlyBudget}: Props) => {
  if (!monthlyBudget) return <></>;
  const {yearMonth, totalBudget, categoryBudgetsList} = monthlyBudget;
  const { data: transactions = [] } = useTransactionsQuery();
  const monthlyExpenses = filterExpensesByYearMonth(transactions, yearMonth);
  console.log(monthlyExpenses);

  const data = useMemo(() => {
    const spentMap: Record<number, number> = {};

    monthlyExpenses.forEach((t) => {
      spentMap[t.category.id] = (spentMap[t.category.id] || 0) + t.amount;
    });

    const chartData: {category: string, type: string, amount: number}[] = [];
    categoryBudgetsList.forEach((cb) => {
      const spent = spentMap[cb.category.id] || 0;
      const remaining = Math.max(cb.plannedAmount - spent, 0);

      chartData.push(
        {category: `${cb.category.icon} ${cb.category.name}`, type: "Spent", amount: spent},
        {category: `${cb.category.icon} ${cb.category.name}`, type: "Remaining", amount: remaining}
      );
    });

    return chartData;
  }, [categoryBudgetsList, monthlyExpenses])

  const config = {
    data: data,
    xField: 'category',
    yField: 'amount',
    stack: true,
    colorField: 'type',
    columnStyle: {
      radius: [6,6,0,0],
    }, 
    legend: {
      position: "top",
    },
    axis: {
      x: {
        title: "Category",
        labelFontSize: 12,
      },
      y: {
        title: "Amount($)",
        labelFontSize: 12
      }
    },
    tooltip: {
    },
  };
  
  return <Column {...config}/>
}