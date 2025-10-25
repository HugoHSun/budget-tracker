import React from "react";
import { Alert, Button, Card, InputNumber, Space, Spin, Tag, Typography, message } from "antd";
import axios from "axios";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import GoalThresholdPolicyService from "@/api/GoalThresholdPolicyService";
import { goalThresholdsKey, useGoalThresholdsQuery } from "@/queries/useGoalThresholdsQuery";

const DEFAULT_THRESHOLDS = [25, 50, 75, 100];

function normalize(values?: readonly number[] | null): number[] {
  if (!values) return [];
  const dedup = new Set<number>();
  for (const value of values) {
    if (typeof value !== "number") continue;
    if (!Number.isFinite(value)) continue;
    const rounded = Math.round(value);
    if (rounded < 1 || rounded > 100) continue;
    dedup.add(rounded);
  }
  return Array.from(dedup).sort((a, b) => a - b);
}

export default function GoalThresholdSettings() {
  const queryClient = useQueryClient();
  const { data, isLoading, isError, error } = useGoalThresholdsQuery();

  const [draft, setDraft] = React.useState<number[]>([...DEFAULT_THRESHOLDS]);
  const [serverThresholds, setServerThresholds] = React.useState<number[]>([...DEFAULT_THRESHOLDS]);
  const [customValue, setCustomValue] = React.useState<number | null>(null);

  React.useEffect(() => {
    if (data !== undefined) {
      const normalized = normalize(data);
      setDraft(normalized);
      setServerThresholds(normalized);
    }
  }, [data]);

  const mutation = useMutation({
    mutationFn: async (thresholds: number[]) => {
      const res = await GoalThresholdPolicyService.update(thresholds);
      return res.data.thresholds;
    },
    onSuccess: (thresholds) => {
      const normalized = normalize(thresholds);
      setDraft(normalized);
      setServerThresholds(normalized);
      queryClient.setQueryData(goalThresholdsKey, normalized);
      message.success("Goal alert thresholds updated");
    },
    onError: (err: unknown) => {
      const msg = axios.isAxiosError(err) ? err.response?.data?.message : null;
      message.error(msg ?? "Failed to update goal alert thresholds");
    },
  });

  const dirty = React.useMemo(() => {
    if (data === undefined && !mutation.isSuccess) return false;
    return JSON.stringify(draft) !== JSON.stringify(serverThresholds);
  }, [data, draft, serverThresholds, mutation.isSuccess]);

  const togglePreset = (value: number) => {
    setDraft((prev) => {
      const next = prev.includes(value)
        ? prev.filter((n) => n !== value)
        : [...prev, value];
      return normalize(next);
    });
  };

  const removeThreshold = (value: number) => {
    setDraft((prev) => normalize(prev.filter((n) => n !== value)));
  };

  const handleAddCustom = () => {
    if (customValue === null || !Number.isFinite(customValue)) return;
    const rounded = Math.round(customValue);
    if (rounded < 1 || rounded > 100) {
      message.warning("Please enter a value between 1 and 100.");
      return;
    }
    setDraft((prev) => normalize([...prev, rounded]));
    setCustomValue(null);
  };

  const handleSave = () => {
    mutation.mutate(draft);
  };

  const handleCancelChanges = () => {
    setDraft(serverThresholds);
    setCustomValue(null);
  };

  const handleUseDefaults = () => {
    setDraft(normalize(DEFAULT_THRESHOLDS));
    setCustomValue(null);
  };

  return (
    <Card className="goal-thresholds-card" bordered>
      <Space direction="vertical" size="middle" style={{ width: "100%" }}>
        <div>
          <Typography.Title level={4} style={{ marginBottom: 4 }}>
            🎯 Goal Alert Thresholds
          </Typography.Title>
          <Typography.Paragraph type="secondary" style={{ marginBottom: 0 }}>
            Choose which savings goal milestones should trigger alerts.
          </Typography.Paragraph>
        </div>

        {isLoading ? (
          <div style={{ display: "flex", justifyContent: "center", padding: "16px 0" }}>
            <Spin tip="Loading thresholds..." />
          </div>
        ) : isError ? (
          <Alert
            type="error"
            showIcon
            message="Could not load goal alert thresholds."
            description={axios.isAxiosError(error) ? error.response?.data?.message : undefined}
          />
        ) : (
          <>
            <Space direction="vertical" size="small" style={{ width: "100%" }}>
              <Typography.Text strong>Quick add</Typography.Text>
              <Space wrap>
                {DEFAULT_THRESHOLDS.map((value) => (
                  <Tag.CheckableTag
                    key={value}
                    checked={draft.includes(value)}
                    onChange={() => togglePreset(value)}
                  >
                    {value}%
                  </Tag.CheckableTag>
                ))}
                <Space.Compact>
                  <InputNumber
                    min={1}
                    max={100}
                    value={customValue}
                    placeholder="Custom %"
                    onChange={setCustomValue}
                    onPressEnter={handleAddCustom}
                  />
                  <Button onClick={handleAddCustom}>Add</Button>
                </Space.Compact>
              </Space>
            </Space>

            <div className="goal-thresholds-selected">
              <Typography.Text type="secondary">Selected:</Typography.Text>
              {draft.length ? (
                draft.map((value) => (
                  <Tag closable key={value} onClose={(e) => {
                    e.preventDefault();
                    removeThreshold(value);
                  }}>
                    {value}%
                  </Tag>
                ))
              ) : (
                <Typography.Text type="secondary">—</Typography.Text>
              )}
              <Tag color="blue" style={{ cursor: "pointer" }} onClick={handleUseDefaults}>
                Use defaults
              </Tag>
              <Tag style={{ cursor: "pointer" }} onClick={handleCancelChanges}>
                Revert
              </Tag>
            </div>

            <div className="goal-thresholds-actions">
              <Button
                type="primary"
                onClick={handleSave}
                loading={mutation.isPending}
                disabled={!dirty || mutation.isPending}
              >
                Save changes
              </Button>
              <Button onClick={handleCancelChanges} disabled={!dirty || mutation.isPending}>
                Cancel
              </Button>
            </div>
          </>
        )}
      </Space>
    </Card>
  );
}
