import React from "react";
import { Card, Col, List, Row } from "antd";
import dayjs from "dayjs";
import type { MonthlyBudgetSummary, Budget } from "@/types/budget";
import BudgetItemCard from "./BudgetItemCard";

type Props = {
  summaries: MonthlyBudgetSummary[];
  onEdit: (yearMonth: string, budget: Budget) => void;
  onDelete: (yearMonth: string, id: string) => void;
};

export default function BudgetList({ summaries, onEdit, onDelete }: Props) {
  return (
    <Row gutter={[16, 16]}>
      {summaries.filter(s => s.budgets.length !== 0).map((s) => (
        <Col key={s.yearMonth} xs={24} lg={12} xl={8}>
          <Card
            title={
              <span style={{fontSize: 20, fontWeight: 600}}>
                {dayjs(s.yearMonth + "-01").format("MMMM YYYY")}
              </span>
            }
            bodyStyle={{paddingTop: 12}}
          >
            <List
              itemLayout="vertical"
              dataSource={sortBudgets(s.budgets)}
              renderItem={(b) => (
                <BudgetItemCard
                  yearMonth={s.yearMonth}
                  budget={b}
                  onEdit={onEdit}
                  onDelete={onDelete}
                />
              )}
            />
          </Card>
        </Col>
      ))}
    </Row>
  );
}

function sortBudgets(budgets: Budget[]) {
  // total first, then categories A→Z
  return [...budgets].sort((a, b) => {
    if (a.kind !== b.kind) return a.kind === "total" ? -1 : 1;
    if (a.kind === "category" && b.kind === "category") {
      return a.categoryName.localeCompare(b.categoryName);
    }
    return 0;
  });
}
