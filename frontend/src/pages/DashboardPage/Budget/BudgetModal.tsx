import React, { useEffect, useMemo } from "react";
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
import type { Budget } from "@/types/budget";
import dayjs, { Dayjs } from "dayjs";
import { useCategoriesQuery } from "@/queries/useCategoriesQuery";

type InitialState =
  | undefined
  | {
  // editing existing OR creating new
  yearMonth?: string; // "YYYY-MM" (if omitted, default to current)
  budget?: Budget; // if present, we edit it
};

type Props = {
  initial?: InitialState;
  onSave: (yearMonth: string, budget: Budget) => void;
  onCancel: () => void;
};

type Kind = Budget["kind"];
const DEFAULT_ALERTS = [25, 50, 75, 100] as const;

export default function BudgetModal({ initial, onSave, onCancel }: Props) {
  const [form] = Form.useForm();
  const { data: categories = [] } = useCategoriesQuery();

  const isEditing = !!initial?.budget;

  const defaults = useMemo(() => {
    const yearMonth =
      initial?.budget?.yearMonth ?? initial?.yearMonth ?? dayjs().format("YYYY-MM");
    const kind: Kind = initial?.budget?.kind ?? "total";

    return {
      yearMonth: dayjs(yearMonth + "-01"),
      kind,
      plannedAmount: initial?.budget?.plannedAmount ?? 0,
      spentAmount: initial?.budget?.spentAmount ?? 0,
      notificationsEnabled: initial?.budget?.notificationsEnabled ?? true,
      alerts: initial?.budget?.alerts ?? [...DEFAULT_ALERTS],
      categoryId: initial?.budget?.kind === "category" ? initial.budget.categoryId : "",
      categoryName: initial?.budget?.kind === "category" ? initial.budget.categoryName : "",
    };
  }, [initial]);

  useEffect(() => {
    form.setFieldsValue(defaults);
  }, [defaults, form]);

  const title = isEditing ? "Edit Budget" : "Create Budget";

  return (
    <Modal
      open
      title={title}
      okText="Save"
      onOk={() => form.submit()}
      onCancel={onCancel}
      destroyOnHidden={true}
    >
      <Form
        form={form}
        layout="vertical"
        initialValues={defaults}
        onFinish={(values) => {
          const yearMonth: string = (values.yearMonth as Dayjs).format("YYYY-MM");
          const kind: Kind = values.kind;

          const base = {
            id: isEditing ? initial!.budget!.id : makeId(kind, yearMonth, values.categoryId),
            yearMonth,
            plannedAmount: Number(values.plannedAmount || 0),
            spentAmount: Number(values.spentAmount || 0),
            alerts: (values.alerts || []).sort((a: number, b: number) => a - b),
            notificationsEnabled: !!values.notificationsEnabled,
          };

          const budget: Budget =
            kind === "total"
              ? { kind: "total", ...base }
              : {
                kind: "category",
                ...base,
                categoryId: String(values.categoryId || "").trim(),
                categoryName: String(values.categoryName || "").trim(),
              };

          onSave(yearMonth, budget);
        }}
      >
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

          <Col span={12}>
            <Form.Item
              name="plannedAmount"
              label="Planned amount (AUD)"
              rules={[{ required: true, type: "number", min: 0 }]}
            >
              <InputNumber min={0} step={1} style={{ width: "100%" }} placeholder="e.g. 1000" />
            </Form.Item>
          </Col>

          <Col span={12}>
            <Form.Item
              name="spentAmount"
              label="Current spent (optional)"
              tooltip="For demos; later computed from transactions"
              rules={[{ type: "number", min: 0 }]}
            >
              <InputNumber min={0} step={1} style={{ width: "100%" }} placeholder="e.g. 200" />
            </Form.Item>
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

          <Col span={24}>
            <Form.Item
              name="notificationsEnabled"
              label="Enable notifications"
              valuePropName="checked"
            >
              <Switch />
            </Form.Item>
          </Col>
        </Row>
      </Form>
    </Modal>
  );
}

/** Renders & binds categoryId/name only when kind === 'category' */
function CategoryFields({ form, categories }: { form: any, categories?: { id: string; name: string; icon: string }[] }) {
  const kind: Kind = Form.useWatch("kind", form);
  if (kind !== "category") return null;

  return (
    <Form.Item
      name="categoryId"
      label="Category ID"
      rules={[{ required: true, message: "Please selcet a category" }]}
      style={{ width: "100%" }}
    >
      <Select>
        {categories?.map((c) => (
          <Select.Option key={c.id} value={c.id}>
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

function makeId(kind: Kind, yearMonth: string, categoryId?: string) {
  return kind === "total" ? `total-${yearMonth}` : `${(categoryId || "cat").toLowerCase()}-${yearMonth}`;
}
