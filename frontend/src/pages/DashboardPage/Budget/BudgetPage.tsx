import React, { useEffect, useState } from "react";
import {Button, Col, Row, Layout} from "antd";
import { budgetApi } from "@/api/budgetApi";
import type { MonthlyBudgetSummary, Budget } from "@/types/budget";
import BudgetList from "./BudgetList";
import BudgetModal from "./BudgetModal";
import {PlusOutlined} from "@ant-design/icons";

import '../Subpage.css';
import './Budgets.css';

export default function BudgetPage() {
  const [data, setData] = useState<MonthlyBudgetSummary[]>([]);
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<{ yearMonth: string; budget?: Budget } | null>(null);

  const refresh = () => setData(budgetApi.list());
  useEffect(() => { refresh(); }, []);

  return (
    <Layout className="subpageLayout">
      <Row justify="space-between" align="middle" className="budgets-header">
        <Col>
          <h2 style={{ margin: 0 }}>💰 Budgets</h2>
        </Col>
        <Col>
          <button onClick={() => { setEditing(null); setModalOpen(true); }} className="add-budget-btn">
            <PlusOutlined/> Add Budget
          </button>
        </Col>
      </Row>

      <BudgetList
        summaries={data}
        onEdit={(yearMonth, budget) => { setEditing({ yearMonth: yearMonth, budget }); setModalOpen(true); }}
        onDelete={(yearMonth, id) => { budgetApi.deleteBudget(yearMonth, id); refresh(); }}
      />

      {modalOpen && (
        <BudgetModal
          initial={editing ?? undefined}
          onCancel={() => setModalOpen(false)}
          onSave={(yearMonth, budget) => { budgetApi.upsertBudget(yearMonth, budget); refresh(); setModalOpen(false); }}
        />
      )}
    </Layout>
  );
}
