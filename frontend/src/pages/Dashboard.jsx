import { Tabs, Button } from "antd";
import { useNavigate } from "react-router-dom";
import NavBar from '../components/NavBar/NavBar.jsx'

const { TabPane } = Tabs;


const Dashboard = () => {
  //TODO: check token if user is logged in, then direct the user to login page if not

  //PLAN to have 2 tabs: 1 tab for expense, 1 tab for goals - each showing brief reports. 
  //In each tab, have a button to go to the corresponding management page.

  const navigate = useNavigate();
  return (
    <>
      <NavBar />
      <div style={{ padding: 20 }}>
        <h1>Dashboard</h1>
        <Tabs defaultActiveKey="1">
          <TabPane tab="Expense" key="1">

            {/* TODO: show brief report for expenses */}

            {/* Button for going to expense management page */}
            <Button type="primary" onClick={() => navigate("/expense")}>
              Go to Expense Management
            </Button>
          </TabPane>
          <TabPane tab="Saving" key="2">
            <p>Saving Goals Section</p>
          </TabPane>
        </Tabs>
      </div>
    </>
    
  )
};
  
export default Dashboard;