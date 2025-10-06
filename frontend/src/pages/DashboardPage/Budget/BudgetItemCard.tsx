import React from "react";
import { Button, Col, Divider, List, Popconfirm, Progress, Row, Space, Tag } from "antd";
import { EditOutlined, DeleteOutlined, BellOutlined, WarningFilled } from "@ant-design/icons";
import type { Budget } from "@/api/types";
import { AlertOutlined } from "@ant-design/icons";
import dayjs from 'dayjs';

import './Budgets.css';

type Props = {
  yearMonth: string;                // e.g. "2025-09"
  budget: any;
  onEdit: (yearMonth: string, id: number, budget: Budget) => void;
  onDelete: (id: number) => void;
};

const currencyFmt = new Intl.NumberFormat("en-AU", {
  style: "currency",
  currency: "AUD",
});

function percent(spent: number, planned: number) {
  return planned <= 0 ? 0 : Math.min(100, Math.round((spent / planned) * 100));
}

function remaining(planned: number, spent: number) {
  return Math.max(0, planned - spent);
}

export default function BudgetItemCard({ yearMonth, budget, onEdit, onDelete }: Props) {
  const p = percent(budget.spent, budget.plannedAmount);
  const rem = remaining(budget.plannedAmount, budget.spent);

  const titleName = budget.label;

  const now = dayjs();
  const isCurrentMonth = now.format("YYYY-MM") === yearMonth;
  const daysInMonth = now.daysInMonth();
  const todayPercent = isCurrentMonth ? (now.date()/daysInMonth) * 100 : 0;

  return (
    <List.Item
      key={budget.id}
      style={{ marginTop: 15, marginBottom: 15, padding: 15 }}
    >
      <Row justify="space-between" align="middle" style={{ marginBottom: 3 }}>
        <Col>
          <Space size={8} align="center">
            <strong style={{ fontSize: 18 }}>{titleName}: {currencyFmt.format(budget.plannedAmount)}</strong>
          </Space>
        </Col>
        <Col>
          <span style={{fontSize: 18}}>{currencyFmt.format(rem)} Left</span>
        </Col>
      </Row>

      {/* Progress bar */}
      <div style={{ marginBottom: 40, position: "relative", width: "100%" }}>
        <Progress
          percent={p}
          size={{height: 40}}
          status={budget.spent > budget.plannedAmount ? "exception" : "active"}
          format={() => (
            <span style={{ paddingLeft: 8, fontSize: '18px' }}>
              {currencyFmt.format(budget.spent)}
            </span>
          )}
          percentPosition={{align: 'start', type: 'inner'}}
        />
      
      {/* Today line */}
      {isCurrentMonth && (
        <>
          <div
            style={{
              position: "absolute",
              top: 0,
              left: `${todayPercent}%`,
              height: "100%",
              width: "2px",
              backgroundColor: "rgba(0, 0, 0, 0.4)",
            }}
          ></div>
          <div
            style={{
              position: "absolute",
              top: "45px",
              left: `${todayPercent}%`,
              transform: "translateX(-50%)",
              fontSize: 12,
              color: "#aaa",
              letterSpacing: 1,
            }}
          >
            TODAY
          </div>
        </>
      )}
      </div>

      <div style={{ display: "flex", alignItems: "center", gap: 8, flexWrap: "wrap", justifyContent:"space-between", marginBottom: 10 }}>
          <Col>
            <span style={{ color: "#888", padding: 10 }}><AlertOutlined /></span>
              {budget.alerts.length
                ? budget.alerts.map((n) => (
                  <Tag key={n} color="default">{n}%</Tag>
                ))
                : <span style={{ color: "#888" }}>—</span>}
          </Col> 
          <Space>
            <Button key="edit" size="middle" icon={<EditOutlined />} onClick={() => onEdit(yearMonth, budget.id, budget)} />
            <Popconfirm
              key="del"
              title="Delete this budget?"
              onConfirm={() => onDelete(budget.id)}
            >
              <Button size="middle" icon={<DeleteOutlined />} danger />
            </Popconfirm>
          </Space>
      </div>
    </List.Item>
  );
}