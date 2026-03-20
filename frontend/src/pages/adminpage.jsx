import React, { useState, useEffect } from "react";
import "../pagescss/adminpage.css";

function AdminPage() {
  const [activeTab, setActiveTab] = useState("dashboard");
  const [dashboardData, setDashboardData] = useState(null);
  const [users, setUsers] = useState([]);
  const [plans, setPlans] = useState([]);
  const [apps, setApps] = useState([]);
  const [claims, setClaims] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showPlanModal, setShowPlanModal] = useState(false);
  const [editingPlan, setEditingPlan] = useState(null);
  const [showUserModal, setShowUserModal] = useState(false);
  const [editingUser, setEditingUser] = useState(null);
  const [searchTerm, setSearchTerm] = useState("");

  // Form state for new/edit plan
  const [planForm, setPlanForm] = useState({
    name: "",
    description: "",
    price: "",
    duration: "Monthly",
    features: "",
    coverageAmount: ""
  });

  const API_BASE_URL = "http://localhost:8080/api/admin";

  useEffect(() => {
    fetchDashboardData();
    fetchUsers();
    fetchPlans();
    fetchApps();
    fetchClaims();
  }, []);

  const fetchDashboardData = async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/dashboard`);
      const data = await response.json();
      setDashboardData(data);
    } catch (error) {
      console.error("Error fetching dashboard data:", error);
    }
  };

  const fetchUsers = async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/users`);
      const data = await response.json();
      setUsers(data);
    } catch (error) {
      console.error("Error fetching users:", error);
    } finally {
      setLoading(false);
    }
  };

  const fetchPlans = async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/plans`);
      const data = await response.json();
      setPlans(data);
    } catch (error) {
      console.error("Error fetching plans:", error);
    }
  };

  const fetchApps = async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/apps`);
      const data = await response.json();
      setApps(data);
    } catch (error) {
      console.error("Error fetching apps:", error);
    }
  };

  const fetchClaims = async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/claims`);
      const data = await response.json();
      setClaims(data);
    } catch (error) {
      console.error("Error fetching claims:", error);
    }
  };

  // Plan CRUD Operations
  const handleCreatePlan = async (e) => {
    e.preventDefault();
    try {
      const response = await fetch(`${API_BASE_URL}/plans`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(planForm)
      });
      
      if (response.ok) {
        fetchPlans();
        setShowPlanModal(false);
        resetPlanForm();
      }
    } catch (error) {
      console.error("Error creating plan:", error);
    }
  };

  const handleUpdatePlan = async (e) => {
    e.preventDefault();
    try {
      const response = await fetch(`${API_BASE_URL}/plans/${editingPlan.id}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(planForm)
      });
      
      if (response.ok) {
        fetchPlans();
        setShowPlanModal(false);
        setEditingPlan(null);
        resetPlanForm();
      }
    } catch (error) {
      console.error("Error updating plan:", error);
    }
  };

  const handleDeletePlan = async (id) => {
    if (window.confirm("Are you sure you want to delete this plan?")) {
      try {
        const response = await fetch(`${API_BASE_URL}/plans/${id}`, {
          method: 'DELETE'
        });
        
        if (response.ok) {
          fetchPlans();
        }
      } catch (error) {
        console.error("Error deleting plan:", error);
      }
    }
  };

  const handleTogglePlanStatus = async (id) => {
    try {
      const response = await fetch(`${API_BASE_URL}/plans/${id}/toggle-status`, {
        method: 'PUT'
      });
      
      if (response.ok) {
        fetchPlans();
      }
    } catch (error) {
      console.error("Error toggling plan status:", error);
    }
  };

  // App Approval Operations
  const handleApproveApp = async (appId) => {
    try {
      const adminId = 1; // Default admin context
      const response = await fetch(`${API_BASE_URL}/apps/${appId}/approve/${adminId}`, { method: 'POST' });
      if (response.ok) fetchApps();
    } catch (error) { console.error("Error approving app", error); }
  };

  const handleRejectApp = async (appId) => {
    try {
      const adminId = 1; 
      const response = await fetch(`${API_BASE_URL}/apps/${appId}/reject/${adminId}?reason=Rejected by admin`, { method: 'POST' });
      if (response.ok) fetchApps();
    } catch (error) { console.error("Error rejecting app", error); }
  };

  // Claim Management Operations
  const handleApproveClaim = async (claimId) => {
    try {
      const adminId = 1;
      const response = await fetch(`${API_BASE_URL}/approve-claim/${claimId}/${adminId}`, { method: 'POST' });
      if (response.ok) fetchClaims();
    } catch (error) { console.error("Error approving claim", error); }
  };

  const handleRejectClaim = async (claimId) => {
    try {
      const adminId = 1;
      const response = await fetch(`${API_BASE_URL}/reject-claim/${claimId}/${adminId}?reason=Rejected by admin`, { method: 'POST' });
      if (response.ok) fetchClaims();
    } catch (error) { console.error("Error rejecting claim", error); }
  };

  // User Operations
  const handleToggleUserStatus = async (id) => {
    try {
      const response = await fetch(`${API_BASE_URL}/users/${id}/toggle-status`, {
        method: 'PUT'
      });
      
      if (response.ok) {
        fetchUsers();
      }
    } catch (error) {
      console.error("Error toggling user status:", error);
    }
  };

  const handleDeleteUser = async (id) => {
    if (window.confirm("Are you sure you want to delete this user?")) {
      try {
        const response = await fetch(`${API_BASE_URL}/users/${id}`, {
          method: 'DELETE'
        });
        
        if (response.ok) {
          fetchUsers();
        }
      } catch (error) {
        console.error("Error deleting user:", error);
      }
    }
  };

  const handleUpdateUser = async (e) => {
    e.preventDefault();
    try {
      const response = await fetch(`${API_BASE_URL}/users/${editingUser.id}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(editingUser)
      });
      
      if (response.ok) {
        fetchUsers();
        setShowUserModal(false);
        setEditingUser(null);
      }
    } catch (error) {
      console.error("Error updating user:", error);
    }
  };

  // Helper functions
  const resetPlanForm = () => {
    setPlanForm({
      name: "",
      description: "",
      price: "",
      duration: "Monthly",
      features: "",
      coverageAmount: ""
    });
  };

  const openEditPlan = (plan) => {
    setEditingPlan(plan);
    setPlanForm({
      name: plan.name,
      description: plan.description,
      price: plan.price,
      duration: plan.duration,
      features: plan.features,
      coverageAmount: plan.coverageAmount
    });
    setShowPlanModal(true);
  };

  const openEditUser = (user) => {
    setEditingUser(user);
    setShowUserModal(true);
  };

  // Filter users based on search
  const filteredUsers = users.filter(user => 
    user.name?.toLowerCase().includes(searchTerm.toLowerCase()) ||
    user.email?.toLowerCase().includes(searchTerm.toLowerCase()) ||
    user.phone?.includes(searchTerm)
  );

  if (loading) {
    return <div className="loading">Loading...</div>;
  }

  return (
    <div className="admin-container">
      {/* Sidebar */}
      <div className="sidebar">
        <h2>Admin Panel</h2>
        <ul>
          <li className={activeTab === "dashboard" ? "active" : ""} 
              onClick={() => setActiveTab("dashboard")}>
            📊 Dashboard
          </li>
          <li className={activeTab === "users" ? "active" : ""} 
              onClick={() => setActiveTab("users")}>
            👥 Users
          </li>
          <li className={activeTab === "plans" ? "active" : ""} 
              onClick={() => setActiveTab("plans")}>
            📋 Subscription Plans
          </li>
          <li className={activeTab === "weather" ? "active" : ""} 
              onClick={() => setActiveTab("weather")}>
            ☁️ Weather
          </li>
          <li className={activeTab === "apps" ? "active" : ""} 
              onClick={() => setActiveTab("apps")}>
            📱 App Approvals
          </li>
          <li className={activeTab === "claims" ? "active" : ""} 
              onClick={() => setActiveTab("claims")}>
            📝 Claims Management
          </li>
          <li onClick={() => window.location.href = "/"}>
            🚪 Logout
          </li>
        </ul>
      </div>

      {/* Main Content */}
      <div className="main-content">
        {/* Dashboard Tab */}
        {activeTab === "dashboard" && dashboardData && (
          <div className="dashboard">
            <h1>Dashboard</h1>
            
            <div className="stats-grid">
              <div className="stat-card">
                <h3>Total Users</h3>
                <p className="stat-number">{dashboardData.totalUsers}</p>
              </div>
              <div className="stat-card">
                <h3>Verified Users</h3>
                <p className="stat-number">{dashboardData.verifiedUsers}</p>
              </div>
              <div className="stat-card">
                <h3>Total Plans</h3>
                <p className="stat-number">{dashboardData.totalPlans}</p>
              </div>
              <div className="stat-card">
                <h3>Active Subscriptions</h3>
                <p className="stat-number">{dashboardData.activeSubscriptions}</p>
              </div>
            </div>

            <div className="charts-section">
              <div className="chart-container">
                <h3>Users by Subscription</h3>
                <div className="subscription-stats">
                  {dashboardData.usersBySubscription && 
                    Object.entries(dashboardData.usersBySubscription).map(([type, count]) => (
                      <div key={type} className="stat-item">
                        <span className="stat-label">{type}:</span>
                        <span className="stat-value">{count}</span>
                      </div>
                    ))
                  }
                </div>
              </div>

              <div className="chart-container">
                <h3>Recent Users</h3>
                <div className="recent-users">
                  {dashboardData.recentUsers?.map(user => (
                    <div key={user.id} className="recent-user-item">
                      <span className="user-name">{user.name}</span>
                      <span className="user-date">
                        {new Date(user.registeredDate).toLocaleDateString()}
                      </span>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          </div>
        )}

        {/* Users Tab */}
        {activeTab === "users" && (
          <div className="users-section">
            <h1>User Management</h1>
            
            <div className="search-bar">
              <input
                type="text"
                placeholder="Search users by name, email or phone..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
              />
            </div>

            <div className="table-container">
              <table>
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Phone</th>
                    <th>Subscription</th>
                    <th>Status</th>
                    <th>Verified</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredUsers.map(user => (
                    <tr key={user.id}>
                      <td>{user.id}</td>
                      <td>{user.name}</td>
                      <td>{user.email}</td>
                      <td>{user.phone}</td>
                      <td>{user.subscriptionType || "None"}</td>
                      <td>
                        <span className={`status-badge ${user.active ? "active" : "inactive"}`}>
                          {user.active ? "Active" : "Inactive"}
                        </span>
                      </td>
                      <td>
                        <span className={`status-badge ${user.verified ? "verified" : "unverified"}`}>
                          {user.verified ? "Verified" : "Unverified"}
                        </span>
                      </td>
                      <td>
                        <button className="btn-edit" onClick={() => openEditUser(user)}>Edit</button>
                        <button className="btn-toggle" onClick={() => handleToggleUserStatus(user.id)}>
                          {user.active ? "Deactivate" : "Activate"}
                        </button>
                        <button className="btn-delete" onClick={() => handleDeleteUser(user.id)}>Delete</button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* Plans Tab */}
        {activeTab === "plans" && (
          <div className="plans-section">
            <div className="section-header">
              <h1>Subscription Plans</h1>
              <button className="btn-primary" onClick={() => setShowPlanModal(true)}>
                + Add New Plan
              </button>
            </div>

            <div className="plans-grid">
              {plans.map(plan => (
                <div key={plan.id} className={`plan-card ${!plan.active ? "inactive" : ""}`}>
                  <h3>{plan.name}</h3>
                  <p className="plan-price">${plan.price}/{plan.duration.toLowerCase()}</p>
                  <p className="plan-description">{plan.description}</p>
                  <p className="plan-coverage">Coverage: ${plan.coverageAmount.toLocaleString()}</p>
                  <div className="plan-features">
                    <h4>Features:</h4>
                    <ul>
                      {plan.features?.split(',').map((feature, index) => (
                        <li key={index}>{feature.trim()}</li>
                      ))}
                    </ul>
                  </div>
                  <div className="plan-actions">
                    <button className="btn-edit" onClick={() => openEditPlan(plan)}>Edit</button>
                    <button className="btn-toggle" onClick={() => handleTogglePlanStatus(plan.id)}>
                      {plan.active ? "Deactivate" : "Activate"}
                    </button>
                    <button className="btn-delete" onClick={() => handleDeletePlan(plan.id)}>Delete</button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Weather Tab */}
        {activeTab === "weather" && dashboardData?.weather && (
          <div className="weather-section">
            <h1>Weather Information</h1>
            <div className="weather-card">
              <div className="weather-header">
                <h2>{dashboardData.weather.location}</h2>
                <div className="weather-icon">{dashboardData.weather.icon}</div>
              </div>
              <div className="weather-details">
                <div className="weather-temp">
                  {dashboardData.weather.temperature}°C
                </div>
                <div className="weather-condition">
                  {dashboardData.weather.condition}
                </div>
                <div className="weather-stats">
                  <div>💧 Humidity: {dashboardData.weather.humidity}%</div>
                  <div>💨 Wind Speed: {dashboardData.weather.windSpeed} km/h</div>
                </div>
              </div>
            </div>
          </div>
        )}

        {/* Apps Tab */}
        {activeTab === "apps" && (
          <div className="users-section">
            <h1>App Link Approvals</h1>
            <div className="table-container">
              <table>
                <thead>
                  <tr>
                    <th>User ID</th>
                    <th>App Name</th>
                    <th>Registered ID</th>
                    <th>Status</th>
                    <th>Date Linked</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {apps.map(app => (
                    <tr key={app.id}>
                      <td>{app.userId}</td>
                      <td>{app.appIcon} {app.appName}</td>
                      <td>{app.registeredId}</td>
                      <td>
                        <span className={`status-badge ${app.status?.toLowerCase() === 'verified' ? 'verified' : app.status?.toLowerCase()}`}>
                          {app.status}
                        </span>
                      </td>
                      <td>{new Date(app.linkedDate).toLocaleDateString()}</td>
                      <td>
                        {app.status === 'PENDING' && (
                          <>
                            <button className="btn-primary" onClick={() => handleApproveApp(app.id)} style={{marginRight: '10px'}}>Verify</button>
                            <button className="btn-delete" onClick={() => handleRejectApp(app.id)}>Reject</button>
                          </>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* Claims Tab */}
        {activeTab === "claims" && (
          <div className="users-section">
            <h1>Claims Management</h1>
            <div className="table-container">
              <table>
                <thead>
                  <tr>
                    <th>User ID</th>
                    <th>App Name</th>
                    <th>Location</th>
                    <th>Complaint</th>
                    <th>Status</th>
                    <th>Date</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {claims.map(claim => (
                    <tr key={claim.id}>
                      <td>{claim.userId}</td>
                      <td>{claim.appName}</td>
                      <td>{claim.location}</td>
                      <td>{claim.complaintType}</td>
                      <td>
                        <span className={`status-badge ${claim.status?.toLowerCase() === 'approved' ? 'verified' : claim.status?.toLowerCase()}`}>
                          {claim.status}
                        </span>
                      </td>
                      <td>{new Date(claim.requestDate).toLocaleDateString()}</td>
                      <td>
                        {claim.status === 'PENDING' && (
                          <>
                            <button className="btn-primary" onClick={() => handleApproveClaim(claim.id)} style={{marginRight: '10px'}}>Approve</button>
                            <button className="btn-delete" onClick={() => handleRejectClaim(claim.id)}>Reject</button>
                          </>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}
      </div>

      {/* Plan Modal */}
      {showPlanModal && (
        <div className="modal">
          <div className="modal-content">
            <h2>{editingPlan ? "Edit Plan" : "Create New Plan"}</h2>
            <form onSubmit={editingPlan ? handleUpdatePlan : handleCreatePlan}>
              <input
                type="text"
                placeholder="Plan Name"
                value={planForm.name}
                onChange={(e) => setPlanForm({...planForm, name: e.target.value})}
                required
              />
              <textarea
                placeholder="Description"
                value={planForm.description}
                onChange={(e) => setPlanForm({...planForm, description: e.target.value})}
                required
              />
              <input
                type="number"
                placeholder="Price"
                value={planForm.price}
                onChange={(e) => setPlanForm({...planForm, price: e.target.value})}
                required
              />
              <select
                value={planForm.duration}
                onChange={(e) => setPlanForm({...planForm, duration: e.target.value})}
              >
                <option value="Monthly">Monthly</option>
                <option value="Quarterly">Quarterly</option>
                <option value="Yearly">Yearly</option>
              </select>
              <textarea
                placeholder="Features (comma separated)"
                value={planForm.features}
                onChange={(e) => setPlanForm({...planForm, features: e.target.value})}
                required
              />
              <input
                type="number"
                placeholder="Coverage Amount"
                value={planForm.coverageAmount}
                onChange={(e) => setPlanForm({...planForm, coverageAmount: e.target.value})}
                required
              />
              <div className="modal-buttons">
                <button type="submit" className="btn-primary">
                  {editingPlan ? "Update" : "Create"}
                </button>
                <button type="button" className="btn-secondary" onClick={() => {
                  setShowPlanModal(false);
                  setEditingPlan(null);
                  resetPlanForm();
                }}>
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* User Modal */}
      {showUserModal && editingUser && (
        <div className="modal">
          <div className="modal-content">
            <h2>Edit User</h2>
            <form onSubmit={handleUpdateUser}>
              <input
                type="text"
                placeholder="Name"
                value={editingUser.name}
                onChange={(e) => setEditingUser({...editingUser, name: e.target.value})}
                required
              />
              <input
                type="email"
                placeholder="Email"
                value={editingUser.email}
                onChange={(e) => setEditingUser({...editingUser, email: e.target.value})}
                required
              />
              <input
                type="tel"
                placeholder="Phone"
                value={editingUser.phone}
                onChange={(e) => setEditingUser({...editingUser, phone: e.target.value})}
                required
              />
              <select
                value={editingUser.subscriptionType || ""}
                onChange={(e) => setEditingUser({...editingUser, subscriptionType: e.target.value})}
              >
                <option value="">No Subscription</option>
                <option value="Basic">Basic</option>
                <option value="Premium">Premium</option>
                <option value="Enterprise">Enterprise</option>
              </select>
              <div className="modal-buttons">
                <button type="submit" className="btn-primary">Update</button>
                <button type="button" className="btn-secondary" onClick={() => {
                  setShowUserModal(false);
                  setEditingUser(null);
                }}>
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default AdminPage;