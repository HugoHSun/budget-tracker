import { Card, Row, Col } from 'antd';

const DashboardHome = () => {
  return (
    <>
      <h2 style={{ marginBottom: 16 }}>Welcome to the Dashboard</h2>
      -- placeholder stats - to be replaced with actual layout and data --
      <Row gutter={16}>
        <Col span={8}>
          <Card title="Total Expenses" bordered={false}>
            $1,200
          </Card>
        </Col>
        <Col span={8}>
          <Card title="Budget Used" bordered={false}>
            65%
          </Card>
        </Col>
        <Col span={8}>
          <Card title="Savings Goal" bordered={false}>
            $3,500
          </Card>
        </Col>
      </Row>
    </>
  );
};

export default DashboardHome;
