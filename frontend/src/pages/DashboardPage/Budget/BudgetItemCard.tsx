import React from "react";
import { Button, Col, Divider, List, Popconfirm, Progress, Row, Space, Tag } from "antd";
import { EditOutlined, DeleteOutlined, BellOutlined, WarningFilled } from "@ant-design/icons";
import type { Budget } from "@/types/budget";

type Props = {
  yearMonth: string;                // e.g. "2025-09"
  budget: Budget;
  onEdit: (yearMonth: string, budget: Budget) => void;
  onDelete: (yearMonth: string, id: string) => void;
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

export default function BudgetItemCard({ yearMonth, budget: b, onEdit, onDelete }: Props) {
  const p = percent(b.spentAmount, b.plannedAmount);
  const rem = remaining(b.plannedAmount, b.spentAmount);

  const titleName = b.kind === "total" ? "Total Budget" : b.categoryName;

  return (
    <List.Item
      key={b.id}
      style={{ marginTop: 15, marginBottom: 15, padding: 15 }}
      actions={[
        <Button key="edit" size="middle" icon={<EditOutlined />} onClick={() => onEdit(yearMonth, b)} />,
        <Popconfirm
          key="del"
          title="Delete this budget?"
          onConfirm={() => onDelete(yearMonth, b.id)}
        >
          <Button size="middle" icon={<DeleteOutlined />} danger />
        </Popconfirm>,
      ]}
    >
      <Row justify="space-between" align="middle" style={{ marginBottom: 3 }}>
        <Col>
          <Space size={8} align="center">
            <strong style={{ fontSize: 18 }}>{titleName}</strong>
            <KindTag kind={b.kind} />
          </Space>
        </Col>
        <Col>
          {b.notificationsEnabled && (
            <Tag icon={<BellOutlined />} color="processing">Alerts</Tag>
          )}
        </Col>
      </Row>

      <Row style={{ marginBottom: 12 }}>
        <Col>
          <strong style={{fontSize: 16}}>Planned: {currencyFmt.format(b.plannedAmount)}</strong>
        </Col>
      </Row>

      <Row gutter={12} align="middle">
        <Col xs={24} md={14}>
          <div style={{ fontSize: 16, marginBottom: 4 }}>
            <b>Spent:</b> {currencyFmt.format(b.spentAmount)}
          </div>
          <div style={{ fontSize: 16 }}>
            <b>Remaining:</b>{" "}
            <span style={{ color: rem === 0 ? "#cf1322" : undefined }}>
        {currencyFmt.format(rem)}
      </span>
          </div>
        </Col>

        <Col xs={24} md={10} style={{ textAlign: "center" }}>
          {b.spentAmount > b.plannedAmount ?  <Progress type="dashboard" percent={p} format={() => <WarningFilled/>} status="exception"/> :
          <Progress type="dashboard" percent={p}/>
          }
          <div style={{ fontSize: 14, color: "#888", marginTop: 8 }}>Used</div>
        </Col>
      </Row>

      <Divider style={{ margin: "12px 0" }} />
      <div style={{ display: "flex", alignItems: "center", gap: 8, flexWrap: "wrap" }}>
        <span style={{ color: "#888" }}>Alert thresholds:</span>
        {b.alerts.length
          ? b.alerts.map((n) => (
            <Tag key={n} color="default">{n}%</Tag>
          ))
          : <span style={{ color: "#888" }}>—</span>}
      </div>
    </List.Item>
  );
}

function KindTag({ kind }: { kind: Budget["kind"] }) {
  return (
    <Tag color={kind === "total" ? "blue" : "green"}>
      {kind === "total" ? "TOTAL" : "CATEGORY"}
    </Tag>
  );
}
