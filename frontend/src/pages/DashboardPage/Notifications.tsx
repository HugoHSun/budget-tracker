import React, { useMemo, useState } from "react";
import { Badge, Button, Divider, Popover, Typography, App, Tag, Space } from "antd";
import { BellOutlined, DeleteOutlined } from "@ant-design/icons";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "@/api/http";

type GoalAlertMsg = {
  id: number;
  title: string;
  message: string;
  createdAt: string; // ISO-8601 from backend (Instant)
};

type GoalAlertsPayload = {
  count: number;
  items: GoalAlertMsg[];
};

type BudgetAlertMsg = {
  id: number;
  budgetId: number;
  title: string | null;
  message: string | null;
  thresholdPercent: number;
  plannedAmount: number;
  triggeredAmount: number;
  latestRatio: number;
  yearMonth: string;
  totalBudget: boolean;
  category: {
    id: number;
    name: string;
    icon: string;
    preset: boolean;
  } | null;
  triggeredAt: string;
};

type BudgetAlertsPayload = {
  count: number;
  items: BudgetAlertMsg[];
};

type UnifiedAlert = {
  key: string;
  id: number;
  source: "goal" | "budget";
  title: string;
  message: string;
  date: string;
  dismissEndpoint: string;
  subtitle?: string;
  thresholdPercent?: number;
};

type AlertsPayload = {
  count: number;
  items: UnifiedAlert[];
};

// --- helpers ---
const toDate = (iso: string) => new Date(iso);

const makeKey = (source: UnifiedAlert["source"], id: number) => `${source}:${id}`;

const formatYearMonth = (value: string | null | undefined) => {
  if (!value) return "";
  const parts = value.split("-");
  if (parts.length < 2) return value;
  const year = Number(parts[0]);
  const month = Number(parts[1]);
  if (Number.isNaN(year) || Number.isNaN(month)) return value;
  const date = new Date(year, month - 1);
  if (Number.isNaN(date.getTime())) return value;
  return date.toLocaleDateString("en-US", { month: "long", year: "numeric" });
};

// simple “this week / last week / older” grouping using date
function groupByTime(items: UnifiedAlert[]) {
  const now = new Date();
  const msDay = 24 * 60 * 60 * 1000;
  const thisWeek: UnifiedAlert[] = [];
  const lastWeek: UnifiedAlert[] = [];
  const others: Record<string, UnifiedAlert[]> = {};

  items.forEach((n) => {
    const d = toDate(n.date);
    const diffDays = Math.floor((now.getTime() - d.getTime()) / msDay);
    if (diffDays < 7) {
      thisWeek.push(n);
    } else if (diffDays < 14) {
      lastWeek.push(n);
    } else {
      const key = d.toLocaleDateString("en-US", { year: "numeric", month: "short", day: "numeric" });
      (others[key] ||= []).push(n);
    }
  });

  // sort newest first inside groups (optional)
  const desc = (a: UnifiedAlert, b: UnifiedAlert) => +toDate(b.date) - +toDate(a.date);
  thisWeek.sort(desc);
  lastWeek.sort(desc);
  Object.values(others).forEach((arr) => arr.sort(desc));

  return { thisWeek, lastWeek, others };
}

const Notifications: React.FC = () => {
  const [open, setOpen] = useState(false);
  const qc = useQueryClient();
  const { message: toast } = App.useApp();

  // 1) fetch list+count (merged goal + budget alerts)
  const { data, isLoading, isError } = useQuery<AlertsPayload>({
    queryKey: ["alerts"],
    queryFn: async () => {
      const [goalRes, budgetRes] = await Promise.all([
        api.get<GoalAlertsPayload>("/goals/alerts"),
        api.get<BudgetAlertsPayload>("/budgets/alerts"),
      ]);

      const goalRaw = goalRes.data.items ?? [];
      const budgetRaw = budgetRes.data.items ?? [];

      const goalAlerts: UnifiedAlert[] = goalRaw.map((item) => ({
        key: makeKey("goal", item.id),
        id: item.id,
        source: "goal",
        title: item.title,
        message: item.message,
        date: item.createdAt,
        dismissEndpoint: `/goals/alerts/${item.id}`,
      }));

      const budgetAlerts: UnifiedAlert[] = budgetRaw.map((item) => {
        const label = item.totalBudget
          ? "Total budget"
          : `${item.category?.name ?? "Budget"}`;
        const subtitleParts = [label, formatYearMonth(item.yearMonth)];
        const subtitle = subtitleParts.filter(Boolean).join(" • ");
        return {
          key: makeKey("budget", item.id),
          id: item.id,
          source: "budget" as const,
          title:
            item.title ??
            `${label} reached ${item.thresholdPercent}%`,
          message:
            item.message ??
            `You have reached ${item.thresholdPercent}% of your ${label.toLowerCase()}.`,
          date: item.triggeredAt ?? new Date().toISOString(),
          dismissEndpoint: `/budgets/alerts/${item.id}`,
          subtitle,
          thresholdPercent: item.thresholdPercent,
        };
      });

      const merged = [...goalAlerts, ...budgetAlerts].sort(
        (a, b) => +toDate(b.date) - +toDate(a.date)
      );
      return {
        count: (goalRes.data.count ?? goalAlerts.length) + (budgetRes.data.count ?? budgetAlerts.length),
        items: merged,
      };
    },
    staleTime: 0,
  });

  const count = data?.count ?? 0;
  const items = data?.items ?? [];

  // 2) dismiss (per-source endpoint) with optimistic update
  const dismissMutation = useMutation<void, unknown, UnifiedAlert, { previous?: AlertsPayload }>({
    mutationFn: async (alert: UnifiedAlert) => {
      await api.patch(alert.dismissEndpoint);
    },
    onMutate: async (alert: UnifiedAlert) => {
      await qc.cancelQueries({ queryKey: ["alerts"] });
      const previous = qc.getQueryData<AlertsPayload>(["alerts"]);
      if (previous) {
        const next: AlertsPayload = {
          count: Math.max(0, previous.count - 1),
          items: previous.items.filter((a) => a.key !== alert.key),
        };
        qc.setQueryData(["alerts"], next);
      }
      return { previous };
    },
    onError: (_err, _variables, ctx) => {
      if (ctx?.previous) qc.setQueryData(["alerts"], ctx.previous);
      toast.error("Failed to dismiss alert. Please try again.");
    },
    onSettled: () => {
      qc.invalidateQueries({ queryKey: ["alerts"] });
    },
  });

  const grouped = useMemo(() => groupByTime(items), [items]);

  const panel = (
    <div
      style={{
        width: 350,
        maxHeight: 400,
        overflowY: "auto",
        background: "#fff",
        boxShadow: "0 2px 8px rgba(0,0,0,0.15)",
        borderRadius: 8,
        padding: 16,
        border: "2px solid #d9d9d9",
      }}
    >
      <div style={{ display: "flex", alignItems: "center", marginBottom: 8 }}>
        <Typography.Title level={5} style={{ margin: 0 }}>
          Notifications {isLoading ? "" : `(${count})`}
        </Typography.Title>
      </div>
      <Divider style={{ margin: "8px 0" }} />

      {isLoading ? (
        <Typography.Text type="secondary">Loading…</Typography.Text>
      ) : isError ? (
        <Typography.Text type="danger">Failed to load alerts.</Typography.Text>
      ) : count === 0 ? (
        <Typography.Text type="secondary">No notifications</Typography.Text>
      ) : (
        <>
          {grouped.thisWeek.length > 0 && (
            <>
              <Typography.Text strong>This week</Typography.Text>
              {grouped.thisWeek.map((n) => (
                <div key={n.key} style={{ display: "flex", gap: 8, margin: "10px 0" }}>
                  <BellOutlined style={{ fontSize: 18, marginTop: 2, color: "#faad14" }} />
                  <div style={{ flex: 1 }}>
                    <Space direction="vertical" size={0}>
                      <Space size={6} align="baseline">
                        <Typography.Text strong>{n.title}</Typography.Text>
                        <Tag color={n.source === "goal" ? "processing" : "volcano"}>
                          {n.source === "goal" ? "Goal" : "Budget"}
                        </Tag>
                        {typeof n.thresholdPercent === "number" && (
                          <Tag color="magenta">{n.thresholdPercent}%</Tag>
                        )}
                      </Space>
                      {n.subtitle && (
                        <Typography.Text type="secondary">{n.subtitle}</Typography.Text>
                      )}
                      <Typography.Text>{n.message}</Typography.Text>
                    </Space>
                  </div>
                  <Button
                    type="text"
                    size="small"
                    aria-label="Dismiss"
                    icon={<DeleteOutlined />}
                    onClick={() => dismissMutation.mutate(n)}
                    loading={
                      dismissMutation.isPending &&
                      dismissMutation.variables?.key === n.key
                    }
                  />
                </div>
              ))}
            </>
          )}

          {grouped.lastWeek.length > 0 && (
            <>
              <Divider style={{ margin: "8px 0" }} />
              <Typography.Text strong>Last week</Typography.Text>
              {grouped.lastWeek.map((n) => (
                <div key={n.key} style={{ display: "flex", gap: 8, margin: "10px 0" }}>
                  <BellOutlined style={{ fontSize: 18, marginTop: 2, color: "#faad14" }} />
                  <div style={{ flex: 1 }}>
                    <Space direction="vertical" size={0}>
                      <Space size={6} align="baseline">
                        <Typography.Text strong>{n.title}</Typography.Text>
                        <Tag color={n.source === "goal" ? "processing" : "volcano"}>
                          {n.source === "goal" ? "Goal" : "Budget"}
                        </Tag>
                        {typeof n.thresholdPercent === "number" && (
                          <Tag color="magenta">{n.thresholdPercent}%</Tag>
                        )}
                      </Space>
                      {n.subtitle && (
                        <Typography.Text type="secondary">{n.subtitle}</Typography.Text>
                      )}
                      <Typography.Text>{n.message}</Typography.Text>
                    </Space>
                  </div>
                  <Button
                    type="text"
                    size="small"
                    aria-label="Dismiss"
                    icon={<DeleteOutlined />}
                    onClick={() => dismissMutation.mutate(n)}
                    loading={
                      dismissMutation.isPending &&
                      dismissMutation.variables?.key === n.key
                    }
                  />
                </div>
              ))}
            </>
          )}

          {Object.entries(grouped.others).map(([dateStr, arr]) => (
            <React.Fragment key={dateStr}>
              <Divider style={{ margin: "8px 0" }} />
              <Typography.Text strong>{dateStr}</Typography.Text>
              {arr.map((n) => (
                <div key={n.key} style={{ display: "flex", gap: 8, margin: "10px 0" }}>
                  <BellOutlined style={{ fontSize: 18, marginTop: 2, color: "#faad14" }} />
                  <div style={{ flex: 1 }}>
                    <Space direction="vertical" size={0}>
                      <Space size={6} align="baseline">
                        <Typography.Text strong>{n.title}</Typography.Text>
                        <Tag color={n.source === "goal" ? "processing" : "volcano"}>
                          {n.source === "goal" ? "Goal" : "Budget"}
                        </Tag>
                        {typeof n.thresholdPercent === "number" && (
                          <Tag color="magenta">{n.thresholdPercent}%</Tag>
                        )}
                      </Space>
                      {n.subtitle && (
                        <Typography.Text type="secondary">{n.subtitle}</Typography.Text>
                      )}
                      <Typography.Text>{n.message}</Typography.Text>
                    </Space>
                  </div>
                  <Button
                    type="text"
                    size="small"
                    aria-label="Dismiss"
                    icon={<DeleteOutlined />}
                    onClick={() => dismissMutation.mutate(n)}
                    loading={
                      dismissMutation.isPending &&
                      dismissMutation.variables?.key === n.key
                    }
                  />
                </div>
              ))}
            </React.Fragment>
          ))}
        </>
      )}
    </div>
  );

  return (
    <Popover
      content={panel}
      trigger="click"
      open={open}
      onOpenChange={setOpen}
      placement="bottomRight"
      overlayStyle={{ padding: 0 }}
      overlayInnerStyle={{ background: "transparent", boxShadow: "none" }}
    >
      <Badge count={count} offset={[6, 0]}>
        <Button type="text" icon={<BellOutlined />} style={{ fontSize: 20 }} />
      </Badge>
    </Popover>
  );
};

export default Notifications;
