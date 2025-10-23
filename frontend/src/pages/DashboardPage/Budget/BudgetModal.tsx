import React, { useEffect, useMemo, useState } from "react";
import {
  Modal,
  Form,
  DatePicker,
  InputNumber,
  Select,
  Switch,
  Radio,
  Space,
  Tag,
  Row,
  Col,
  Typography,
} from "antd";
import { BudgetCheckResponse, CreateOrUpdateBudgetReq } from "@/api/types";
import dayjs, { Dayjs } from "dayjs";
import { useCategoriesQuery } from "@/queries/useCategoriesQuery";
import BudgetsService from "@/api/BudgetsService";

type InitialState =
  | undefined
  | {
  // editing existing OR creating new
  yearMonth?: string; // "YYYY-MM" (if omitted, default to current)
  id?: number;
  budget?; // if present, we edit it
};

type Props = {
  initial?: InitialState;
  onSave: (create: boolean, id:number, budget: CreateOrUpdateBudgetReq) => void;
  onCancel: () => void;
};

const DEFAULT_ALERTS = [25, 50, 75, 100] as const;

export default function BudgetModal({ initial, onSave, onCancel }: Props) {
  const [form] = Form.useForm();
  const { data: categories = [] } = useCategoriesQuery();
  const [openProceedUpdateModal, setOpenProceedUpdateModal] = useState(false);
  const [ pendingRequest, setPendingRequest ] = useState<CreateOrUpdateBudgetReq>(null);
  const [ existingBudgetInfo, setExistingBudgetInfo ] = useState<BudgetCheckResponse>(null);
  const [ editBudgetId, setEditBudgetId ] = useState(null);
  
  const cleanUpProceedUpdateModal = () => {
    hideProceedUpdateModal();
    setPendingRequest(null);
    setExistingBudgetInfo(null);
  }

  const showProceedUpdateModal = () => {
    setOpenProceedUpdateModal(true);
  };

  const hideProceedUpdateModal = () => {
    setOpenProceedUpdateModal(false);
  };

  function handleUpdate() {
    if (pendingRequest) {
      onSave(false, editBudgetId, pendingRequest);
      cleanUpProceedUpdateModal();
    }
  }

  function handleCancel() {
    cleanUpProceedUpdateModal();
    setEditBudgetId(null);
    onCancel();
  }

  function findCategoryWithId(catId) {
    return categories.find(item => item.id === catId);
  }
  
  const isEditing = !!initial?.budget;
  useEffect(() => {
    if (isEditing && initial?.id) {
      setEditBudgetId(initial.id);
    }
  }, [isEditing, initial]);

  const defaults = useMemo(() => {
    const yearMonth =
      initial?.yearMonth ?? initial?.yearMonth ?? dayjs().format("YYYY-MM");

    let isCategoryBudget = initial ? (initial?.budget.categoryId !== null) : false;

    return {
      yearMonth: dayjs(yearMonth + "-01"),
      plannedAmount: initial?.budget?.plannedAmount ?? 0,
      alerts: initial?.budget?.alerts ?? [...DEFAULT_ALERTS],
      categoryId: isCategoryBudget ? initial.budget.categoryId : "",
      categoryName: isCategoryBudget ? initial.budget.label : "",
      kind: isCategoryBudget ? "category" : "total"
    };
  }, [initial]);

  useEffect(() => {
    form.setFieldsValue(defaults);
  }, [defaults, form]);

  const title = isEditing ? "Edit Budget" : "Create Budget";

  function ProceedModalContent() {
    if (pendingRequest === null){
      return;
    }
    let catName = "";
    if (pendingRequest.categoryId === null) {
      // total budget 
      catName = "Total";
    } else {
      catName = findCategoryWithId(pendingRequest.categoryId).name;
    }

    return (
      <>
        <p>There is a {catName} budget in {pendingRequest.yearMonth} with: </p>
        <p>Planned amount: {existingBudgetInfo.existingPlannedAmount}</p>
        <p>Alerts at (%): {existingBudgetInfo.existingAlerts.join(", ")}</p>
        
        <p>Would you like to proceed to update the budget to</p>
        <p>Planned amount: {pendingRequest.plannedAmount}</p>
        <p>Alerts at (%): {pendingRequest.alerts.join(", ")}</p>
      </>
    )
  }

  return (
    <>
    <Modal
      open
      title={title}
      okText="Save"
      onOk={() => form.submit()}
      onCancel={handleCancel}
      destroyOnHidden={true}
    >
      <Form
        form={form}
        layout="vertical"
        initialValues={defaults}
        onFinish={async (values) => {
          const yearMonth: string = (values.yearMonth as Dayjs).format("YYYY-MM");
          const categoryId = values.categoryId ? values.categoryId : null;
          const budget: CreateOrUpdateBudgetReq = {
            categoryId: values.categoryId ? values.categoryId : null,
            plannedAmount: Number(values.plannedAmount || 0),
            yearMonth: yearMonth,
            alerts: (values.alerts || []).sort((a: number, b: number) => a - b),
          }

          if (isEditing) {
            onSave(false, editBudgetId, budget);
            cleanUpProceedUpdateModal();
          } else {
            const { data: budgetCheckResponse } = await BudgetsService.check(yearMonth, categoryId);
            if (budgetCheckResponse.exists) {
              setExistingBudgetInfo(budgetCheckResponse);
              setEditBudgetId(budgetCheckResponse.existingBudgetId);
              setPendingRequest(budget);
              showProceedUpdateModal();
            } else {
              onSave(true, null, budget);
              cleanUpProceedUpdateModal();
            }
          }
        }}
      >
        <Form.Item
          name="plannedAmount"
          label="Planned amount ($)"
          rules={[{ required: true, type: "number", min: 0 }]}
        >
          <InputNumber min={0} step={1} style={{ width: "100%" }} placeholder="e.g. 1000" />
        </Form.Item>
        <Row gutter={12}>
          <Col span={12}>
            <Form.Item name="yearMonth" label="Month" rules={[{ required: true }]}>
              <DatePicker picker="month" style={{ width: "100%" }} />
            </Form.Item>
          </Col>

          <Col span={12}>
            <Form.Item name="kind" label="Budget type" rules={[{ required: true }]}>
              <Radio.Group buttonStyle="solid" style={{ width: "100%" }}>
                <Radio.Button value="total" style={{ width: "50%", textAlign: "center" }}>
                  Total
                </Radio.Button>
                <Radio.Button value="category" style={{ width: "50%", textAlign: "center" }}>
                  Category
                </Radio.Button>
              </Radio.Group>
            </Form.Item>
          </Col>

          {/* Category-only fields */}
          <Col span={24}>
            <CategoryFields form={form} categories={categories}/>
          </Col>

          {/* Alert thresholds */}
          <Col span={24}>
            <Form.Item label="Alert thresholds">
              <AlertChips form={form} />
            </Form.Item>

            <Form.Item
              name="alerts"
              hidden
            >
              <InputNumber hidden />
            </Form.Item>
          </Col>
        </Row>
      </Form>
    </Modal>
    <Modal
        title="⚠️ Warning"
        open={openProceedUpdateModal}
        onOk={handleUpdate}
        onCancel={hideProceedUpdateModal}
        okText="Proceed"
        cancelText="Discard Change"
      >
        <ProceedModalContent />
    </Modal>
    </>
  );
}

/** Renders & binds categoryId/name only when kind === 'category' */
function CategoryFields({ form, categories }: { form: any, categories?: { id: string; name: string; icon: string }[] }) {
  const kind = Form.useWatch("kind", form);
  if (kind !== "category") return null;

  return (
    <Form.Item
      name="categoryId"
      label="Category"
      rules={[{ required: true, message: "Please selcet a category" }]}
      style={{ width: "100%" }}
    >
      <Select 
        showSearch
        placeholder="Select category"
        optionFilterProp="label"
        filterOption={(input, option) => 
          (option?.label as string)?.toLowerCase().includes(input.toLowerCase())
        }
      >
        {categories?.map((c) => (
          <Select.Option key={c.id} value={c.id} label={c.name}>
            {`${c.icon} ${c.name}`}
          </Select.Option>
        ))}
      </Select>
    </Form.Item>
  );
}

/** Presets + custom adder + closable selected tags + reset */
function AlertChips({ form }: { form: any }) {
  const preset = [...DEFAULT_ALERTS];

  const current: number[] = Form.useWatch("alerts", form) || [];
  const setAlerts = (next: number[]) =>
    form.setFieldsValue({ alerts: Array.from(new Set(next)).sort((a, b) => a - b) });

  const toggle = (n: number) => {
    const set = new Set(current);
    set.has(n) ? set.delete(n) : set.add(n);
    setAlerts([...set]);
  };

  const remove = (n: number) => setAlerts(current.filter((x) => x !== n));
  const reset = () => setAlerts(preset);

  return (
    <Space direction="vertical" size={8} style={{ width: "100%" }}>
      {/* Preset chips */}
      <Space wrap>
        {preset.map((n) => (
          <Tag.CheckableTag key={n} checked={current.includes(n)} onChange={() => toggle(n)}>
            {n}%
          </Tag.CheckableTag>
        ))}

        {/* Custom adder */}
        <InlineCustomPercent onAdd={(n) => setAlerts([...current, n])} />
      </Space>

      {/* Selected list (closable) */}
      <div style={{ display: "flex", alignItems: "center", gap: 8, flexWrap: "wrap" }}>
        <Typography.Text type="secondary">Selected:</Typography.Text>
        {current.length ? (
          current.map((n) => (
            <Tag key={n} closable onClose={() => remove(n)}>
              {n}%
            </Tag>
          ))
        ) : (
          <Typography.Text type="secondary">—</Typography.Text>
        )}
        <Tag color="blue" style={{ cursor: "pointer", marginLeft: 8 }} onClick={reset}>
          Reset
        </Tag>
      </div>
    </Space>
  );
}

function InlineCustomPercent({ onAdd }: { onAdd: (n: number) => void }) {
  const [value, setValue] = React.useState<string>("");
  const [error, setError] = React.useState<string | null>(null);

  const commit = () => {
    const n = Number(value);
    if (!Number.isFinite(n)) return; // ignore empty/invalid

    const rounded = Math.round(n);
    if (rounded < 1 || rounded > 100) {
      setError("Please enter a percentage between 1 and 100.");
      return;
    }

    setError(null);
    onAdd(rounded);
    setValue("");
  };

  const outOfRange =
    value !== "" &&
    Number.isFinite(Number(value)) &&
    (Number(value) < 1 || Number(value) > 100);

  return (
    <div style={{ width: 160 }}>
      <Form.Item
        validateStatus={outOfRange ? "error" : ""}
        help={error}
        style={{ marginBottom: 0 }}
      >
        <Space.Compact>
          <InputNumber
            value={value as any}
            status={outOfRange ? "error" : undefined}
            placeholder="Custom %"
            onChange={(v) => setValue(String(v ?? ""))}
            onPressEnter={commit}
            style={{ width: 120 }}
          />
          <Tag
            color="default"
            style={{
              cursor: "pointer",
              display: "flex",
              alignItems: "center",
              padding: "0 12px",
            }}
            onClick={commit}
          >
            Add
          </Tag>
        </Space.Compact>
      </Form.Item>
    </div>
  );
}