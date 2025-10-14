import React, { useMemo, useState } from "react";
import { Badge, Button, Divider, Popover, Typography, App } from "antd";
import { BellOutlined, DeleteOutlined } from "@ant-design/icons";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "@/api/http";

type GoalAlertMsg = {
  id: number;
  title: string;
  message: string;
  createdAt: string; // ISO-8601 from backend (Instant)
};

type AlertsPayload = {
  count: number;
  items: GoalAlertMsg[];
};

// --- helpers ---
const toDate = (iso: string) => new Date(iso);

// simple “this week / last week / older” grouping using createdAt
function groupByTime(items: GoalAlertMsg[]) {
  const now = new Date();
  const msDay = 24 * 60 * 60 * 1000;
  const thisWeek: GoalAlertMsg[] = [];
  const lastWeek: GoalAlertMsg[] = [];
  const others: Record<string, GoalAlertMsg[]> = {};

  items.forEach((n) => {
    const d = toDate(n.createdAt);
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
  const desc = (a: GoalAlertMsg, b: GoalAlertMsg) => +toDate(b.createdAt) - +toDate(a.createdAt);
  thisWeek.sort(desc);
  lastWeek.sort(desc);
  Object.values(others).forEach((arr) => arr.sort(desc));

  return { thisWeek, lastWeek, others };
}

const Notifications: React.FC = () => {
  const [open, setOpen] = useState(false);
  const qc = useQueryClient();
  const { message: toast } = App.useApp();

  // 1) fetch list+count (merged endpoint)
  const { data, isLoading, isError } = useQuery<AlertsPayload>({
    queryKey: ["alerts"],
    queryFn: async () => (await api.get("/goals/alerts")).data,
    staleTime: 0,
  });

  const count = data?.count ?? 0;
  const items = data?.items ?? [];

  // 2) dismiss (PATCH /goals/alerts/{id}) with optimistic update
  const dismissMutation = useMutation({
    mutationFn: async (id: number) => api.patch(`/goals/alerts/${id}`),
    onMutate: async (id: number) => {
      await qc.cancelQueries({ queryKey: ["alerts"] });
      const previous = qc.getQueryData<AlertsPayload>(["alerts"]);
      if (previous) {
        const next: AlertsPayload = {
          count: Math.max(0, previous.count - 1),
          items: previous.items.filter((a) => a.id !== id),
        };
        qc.setQueryData(["alerts"], next);
      }
      return { previous };
    },
    onError: (_err, _id, ctx) => {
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
                <div key={n.id} style={{ display: "flex", gap: 8, margin: "10px 0" }}>
                  <BellOutlined style={{ fontSize: 18, marginTop: 2, color: "#faad14" }} />
                  <div style={{ flex: 1 }}>
                    <Typography.Text strong>{n.title}</Typography.Text>
                    <br />
                    <Typography.Text>{n.message}</Typography.Text>
                  </div>
                  <Button
                    type="text"
                    size="small"
                    aria-label="Dismiss"
                    icon={<DeleteOutlined />}
                    onClick={() => dismissMutation.mutate(n.id)}
                    loading={dismissMutation.isPending && dismissMutation.variables === n.id}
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
                <div key={n.id} style={{ display: "flex", gap: 8, margin: "10px 0" }}>
                  <BellOutlined style={{ fontSize: 18, marginTop: 2, color: "#faad14" }} />
                  <div style={{ flex: 1 }}>
                    <Typography.Text strong>{n.title}</Typography.Text>
                    <br />
                    <Typography.Text>{n.message}</Typography.Text>
                  </div>
                  <Button
                    type="text"
                    size="small"
                    aria-label="Dismiss"
                    icon={<DeleteOutlined />}
                    onClick={() => dismissMutation.mutate(n.id)}
                    loading={dismissMutation.isPending && dismissMutation.variables === n.id}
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
                <div key={n.id} style={{ display: "flex", gap: 8, margin: "10px 0" }}>
                  <BellOutlined style={{ fontSize: 18, marginTop: 2, color: "#faad14" }} />
                  <div style={{ flex: 1 }}>
                    <Typography.Text strong>{n.title}</Typography.Text>
                    <br />
                    <Typography.Text>{n.message}</Typography.Text>
                  </div>
                  <Button
                    type="text"
                    size="small"
                    aria-label="Dismiss"
                    icon={<DeleteOutlined />}
                    onClick={() => dismissMutation.mutate(n.id)}
                    loading={dismissMutation.isPending && dismissMutation.variables === n.id}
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
