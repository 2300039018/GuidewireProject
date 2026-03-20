import React, { useState, useEffect } from "react";
import "../pagescss/adminpage.css"; // Reuse adminpage.css for EXACT matching theme

function CustomerPage() {
  const [activeTab, setActiveTab] = useState("dashboard");
  const [dashboardData, setDashboardData] = useState(null);
  const [loading, setLoading] = useState(true);
  
  // App linking state
  const [selectedApp, setSelectedApp] = useState("");
  const [registeredId, setRegisteredId] = useState("");
  
  // Claim state
  const [claimApp, setClaimApp] = useState("");
  const [claimLocation, setClaimLocation] = useState("");
  const [claimType, setClaimType] = useState("");
  
  // Withdraw state
  const [withdrawAmount, setWithdrawAmount] = useState("");
  const [showWithdrawModal, setShowWithdrawModal] = useState(false);
  
  const [notification, setNotification] = useState(null);
  const [canClaimToday, setCanClaimToday] = useState(true);

  const userId = localStorage.getItem("userId") || 1; // Fallback to 1 if not logged in

  useEffect(() => {
    fetchDashboardData();
    checkCanClaimToday();
  }, []);

  const checkCanClaimToday = async () => {
    try {
      const response = await fetch(`http://localhost:8080/api/customer/can-claim/${userId}`);
      const data = await response.json();
      setCanClaimToday(data.canClaim);
    } catch (error) {
      console.error("Error checking claim status:", error);
    }
  };

  const fetchDashboardData = async () => {
    try {
      const response = await fetch(`http://localhost:8080/api/customer/dashboard/${userId}`);
      const data = await response.json();
      setDashboardData(data);
    } catch (error) {
      console.error("Error fetching dashboard data:", error);
    } finally {
      setLoading(false);
    }
  };

  const handleLinkApp = async (e) => {
    e.preventDefault();
    try {
      const response = await fetch(`http://localhost:8080/api/customer/link-app/${userId}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          appName: selectedApp,
          registeredId: registeredId
        })
      });
      
      const data = await response.json();
      if (data.status === 'success') {
        fetchDashboardData();
        setSelectedApp("");
        setRegisteredId("");
        showNotification(data.message, 'success');
      } else {
        showNotification(data.message, 'error');
      }
    } catch (error) {
      console.error("Error linking app:", error);
      showNotification("Error linking app", 'error');
    }
  };

  const handleClaimRequest = async (e) => {
    e.preventDefault();
    try {
      const response = await fetch(`http://localhost:8080/api/customer/claim-request/${userId}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          appName: claimApp,
          location: claimLocation,
          complaintType: claimType
        })
      });
      
      const data = await response.json();
      if (data.status === 'success') {
        fetchDashboardData();
        checkCanClaimToday();
        setClaimApp("");
        setClaimLocation("");
        setClaimType("");
        showNotification(data.message, 'success');
      } else {
        showNotification(data.message, 'error');
      }
    } catch (error) {
      console.error("Error submitting claim:", error);
      showNotification("Error submitting claim", 'error');
    }
  };

  const handleWithdraw = async (e) => {
    e.preventDefault();
    try {
      const response = await fetch(`http://localhost:8080/api/customer/withdraw/${userId}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          amount: parseFloat(withdrawAmount)
        })
      });
      
      const data = await response.json();
      if (data.status === 'success') {
        fetchDashboardData();
        setWithdrawAmount("");
        setShowWithdrawModal(false);
        showNotification(data.message, 'success');
      } else {
        showNotification(data.message, 'error');
      }
    } catch (error) {
      console.error("Error withdrawing:", error);
      showNotification("Error withdrawing money", 'error');
    }
  };

  const handleBuyPlan = async (planId, planName) => {
    if (window.confirm(`Are you sure you want to subscribe to the ${planName} plan?`)) {
      try {
        const response = await fetch(`http://localhost:8080/api/customer/buy-plan/${userId}/${planId}`, {
          method: 'POST'
        });
        
        const data = await response.json();
        if (data.status === 'success') {
          fetchDashboardData();
          showNotification(data.message, 'success');
        } else {
          showNotification(data.message, 'error');
        }
      } catch (error) {
        console.error("Error buying plan:", error);
        showNotification("Error purchasing plan", 'error');
      }
    }
  };

  const handleLogout = () => {
    localStorage.removeItem("userId");
    window.location.href = "/";
  };

  const showNotification = (message, type) => {
    setNotification({ message, type });
    setTimeout(() => setNotification(null), 3000);
  };

  const getStatusClass = (status) => {
    switch(status?.toUpperCase()) {
      case 'VERIFIED':
      case 'APPROVED':
      case 'SUCCESS':
        return 'status-badge verified';
      case 'PENDING':
        return 'status-badge pending';
      case 'REJECTED':
      case 'INACTIVE':
        return 'status-badge rejected';
      default:
        return 'status-badge';
    }
  };

  if (loading) {
    return <div className="loading">Loading...</div>;
  }

  return (
    <div className="admin-container">
      {/* Sidebar */}
      <div className="sidebar">
        <h2>SECURE<span>LIFE</span></h2>
        <ul>
          <li className={activeTab === 'dashboard' ? 'active' : ''} onClick={() => setActiveTab('dashboard')}>📊 Dashboard</li>
          <li className={activeTab === 'apps' ? 'active' : ''} onClick={() => setActiveTab('apps')}>📱 Linked Apps</li>
          <li className={activeTab === 'claims' ? 'active' : ''} onClick={() => setActiveTab('claims')}>🌧️ Rain Claims</li>
          <li className={activeTab === 'plans' ? 'active' : ''} onClick={() => setActiveTab('plans')}>📋 Insurance Plans</li>
          <li className={activeTab === 'history' ? 'active' : ''} onClick={() => setActiveTab('history')}>📜 History</li>
          <br /><br />
          <li onClick={handleLogout}>🚪 Logout</li>
        </ul>
      </div>

      {/* Main Content */}
      <div className="main-content">
        <div className="section-header" style={{marginBottom: "2rem", display: "flex", justifyContent: "space-between", borderBottom: "1px solid #e0e0e0", paddingBottom: "1rem"}}>
           <h1>
              {activeTab === 'dashboard' && 'Customer Dashboard'}
              {activeTab === 'apps' && 'Manage Linked Apps'}
              {activeTab === 'claims' && 'Submit Rain Claims'}
              {activeTab === 'plans' && 'Insurance Plans'}
              {activeTab === 'history' && 'Transaction History'}
           </h1>
           <div style={{display: 'flex', alignItems: 'center', gap: '2rem'}}>
             <div>
               <span style={{fontSize: '0.8rem', color: '#666', textTransform: 'uppercase', fontWeight: 600, display: 'block'}}>Wallet Balance</span>
               <span style={{fontSize: '1.5rem', fontWeight: 800, color: '#C4A478'}}>₹{dashboardData?.walletBalance?.toFixed(2)}</span>
             </div>
             <button className="btn-primary" onClick={() => setShowWithdrawModal(true)}>Withdraw</button>
           </div>
        </div>

        {notification && (
          <div style={{
            position: 'fixed', top: '20px', right: '20px',
            background: notification.type === 'success' ? '#10b981' : '#ef4444',
            color: 'white', padding: '15px 25px', borderRadius: '4px', zIndex: 1000
          }}>
            {notification.message}
          </div>
        )}

        {/* Dashboard Tab */}
        {activeTab === 'dashboard' && (
          <>
            <div className="stats-grid">
              <div className="stat-card">
                <h3>Total Claims Amount</h3>
                <div className="stat-number">₹{dashboardData?.totalClaimsReceived?.toFixed(2) || '0.00'}</div>
              </div>
              <div className="stat-card">
                <h3>Linked Apps</h3>
                <div className="stat-number">{dashboardData?.registeredApps?.length || 0}</div>
              </div>
              <div className="stat-card">
                <h3>Active Plans</h3>
                <div className="stat-number">{dashboardData?.purchasedPlans?.length || 0}</div>
              </div>
            </div>

            <div className="charts-section">
              <div className="chart-container">
                <h3>👤 Profile Information</h3>
                <div className="recent-users">
                  <div className="recent-user-item">
                    <span className="user-name">Name</span>
                    <span className="user-date" style={{fontWeight: 'bold', color: 'black'}}>{dashboardData?.userProfile?.name}</span>
                  </div>
                  <div className="recent-user-item">
                    <span className="user-name">Username</span>
                    <span className="user-date" style={{fontWeight: 'bold', color: 'black'}}>{dashboardData?.userProfile?.username}</span>
                  </div>
                  <div className="recent-user-item">
                    <span className="user-name">Phone</span>
                    <span className="user-date" style={{fontWeight: 'bold', color: 'black'}}>{dashboardData?.userProfile?.phone}</span>
                  </div>
                  <div className="recent-user-item">
                    <span className="user-name">Profile Status</span>
                    <span className={getStatusClass(dashboardData?.userProfile?.verified ? 'VERIFIED' : 'PENDING')}>
                      {dashboardData?.userProfile?.verified ? 'Verified' : 'Pending'}
                    </span>
                  </div>
                </div>
              </div>

              <div className="chart-container">
                <h3>📋 Active Subscription</h3>
                {dashboardData?.purchasedPlans?.length > 0 ? (
                  dashboardData.purchasedPlans.map(plan => (
                    <div key={plan.id} style={{padding: '1.5rem', background: '#f4f4f4', borderLeft: '5px solid #000', borderRadius: '4px'}}>
                      <h4 style={{fontSize: '1.3rem', marginBottom: '0.5rem'}}>{plan.name}</h4>
                      <p style={{color: '#666', marginBottom: '1rem'}}>{plan.description}</p>
                      <span className="status-badge verified">Currently Active</span>
                    </div>
                  ))
                ) : (
                  <p style={{color: '#777', padding: '1rem', background: '#f4f4f4', borderRadius: '4px', textAlign: 'center'}}>No Active Plans. Go to Insurance Plans to buy one.</p>
                )}
              </div>
            </div>
          </>
        )}

        {/* Linked Apps Tab */}
        {activeTab === 'apps' && (
          <>
            <div className="charts-section">
              <div className="chart-container">
                <h3>🔗 Link New Account</h3>
                <form onSubmit={handleLinkApp} style={{display: 'flex', flexDirection: 'column', gap: '1rem', marginTop: '1rem'}}>
                  <select 
                    value={selectedApp} 
                    onChange={(e) => setSelectedApp(e.target.value)}
                    required
                    style={{padding: '1rem', border: '1px solid #ccc', borderRadius: '4px'}}
                  >
                    <option value="">Select Delivery App</option>
                    <option value="Zomato">Zomato</option>
                    <option value="Swiggy">Swiggy</option>
                    <option value="Rapido">Rapido</option>
                    <option value="Zepto">Zepto</option>
                    <option value="Amazon">Amazon</option>
                  </select>
                  <input
                    type="text"
                    placeholder="Registered ID / Phone Number"
                    value={registeredId}
                    onChange={(e) => setRegisteredId(e.target.value)}
                    required
                    style={{padding: '1rem', border: '1px solid #ccc', borderRadius: '4px'}}
                  />
                  <button type="submit" className="btn-primary">Submit Verification</button>
                </form>
              </div>

              <div className="chart-container">
                <h3>📱 Your Linked Apps</h3>
                <div className="recent-users">
                  {dashboardData?.registeredApps?.map(app => (
                    <div key={app.id} className="recent-user-item">
                      <div style={{display: 'flex', alignItems: 'center', gap: '1rem'}}>
                        <span style={{fontSize: '1.5rem'}}>{app.appIcon}</span>
                        <div>
                          <span className="user-name" style={{display: 'block'}}>{app.appName}</span>
                          <span className="user-date">ID: {app.registeredId}</span>
                        </div>
                      </div>
                      <span className={getStatusClass(app.status)}>{app.status}</span>
                    </div>
                  ))}
                  {(!dashboardData?.registeredApps || dashboardData.registeredApps.length === 0) && (
                     <p>No apps linked yet.</p>
                  )}
                </div>
              </div>
            </div>
          </>
        )}

        {/* Claims Tab */}
        {activeTab === 'claims' && (
          <div className="chart-container" style={{maxWidth: '800px', margin: '0 auto'}}>
             <h3>🌧️ Make a Claim</h3>
             {!canClaimToday ? (
               <div style={{background: '#ffebee', color: '#c62828', padding: '1.5rem', borderRadius: '4px', textAlign: 'center', fontWeight: 'bold'}}>
                 You have already submitted a claim today. Please try again tomorrow.
               </div>
             ) : (
               <form onSubmit={handleClaimRequest} style={{display: 'flex', flexDirection: 'column', gap: '1rem', marginTop: '1rem'}}>
                  <select 
                    value={claimApp} 
                    onChange={(e) => setClaimApp(e.target.value)}
                    required
                    style={{padding: '1rem', border: '1px solid #ccc', borderRadius: '4px'}}
                  >
                    <option value="">Select Verified App</option>
                    {dashboardData?.registeredApps
                      ?.filter(app => app.status === 'VERIFIED')
                      .map(app => (
                        <option key={app.id} value={app.appName}>{app.appName}</option>
                      ))
                    }
                  </select>
                  <select 
                    value={claimLocation} 
                    onChange={(e) => setClaimLocation(e.target.value)}
                    required
                    style={{padding: '1rem', border: '1px solid #ccc', borderRadius: '4px'}}
                  >
                    <option value="">Select Location</option>
                    {dashboardData?.availableLocations?.map(loc => (
                      <option key={loc.city} value={loc.city}>{loc.city}, {loc.state}</option>
                    ))}
                  </select>
                  <select 
                    value={claimType} 
                    onChange={(e) => setClaimType(e.target.value)}
                    required
                    style={{padding: '1rem', border: '1px solid #ccc', borderRadius: '4px'}}
                  >
                    <option value="">Complaint Type</option>
                    <option value="Heavy Rain">Heavy Rain</option>
                    <option value="Storm">Storm</option>
                    <option value="Flood">Flood</option>
                  </select>
                  <button type="submit" className="btn-primary" style={{marginTop: '1rem'}}>Submit Claim Request</button>
               </form>
             )}
          </div>
        )}

        {/* Plans Tab */}
        {activeTab === 'plans' && (
          <div className="plans-grid">
            {dashboardData?.availablePlans?.map(plan => (
              <div key={plan.id} className="plan-card">
                <h3>{plan.name}</h3>
                <p className="plan-price">₹{plan.price}</p>
                <div className="plan-coverage">Coverage Amount: ₹{plan.coverageAmount.toLocaleString()}</div>
                <p className="plan-description" style={{marginBottom: '1rem'}}>{plan.description}</p>
                
                <div className="plan-features">
                  <h4>FEATURES INCLUDED</h4>
                  <ul>
                    {plan.features?.split(',').map((feature, idx) => (
                      <li key={idx}>{feature.trim()}</li>
                    ))}
                  </ul>
                </div>
                <div className="plan-actions">
                  {dashboardData?.purchasedPlans?.some(p => p.id === plan.id) ? (
                    <button className="btn-primary" disabled style={{ opacity: 1, backgroundColor: '#C4A478', color: '#000', cursor: 'default' }}>
                       Active Plan ✓
                    </button>
                  ) : (
                    <button className="btn-primary" onClick={() => handleBuyPlan(plan.id, plan.name)}>
                      Buy Plan Instantly
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}

        {/* History Tab */}
        {activeTab === 'history' && (
          <div className="charts-section">
            <div className="chart-container">
              <h3>💰 Wallet Transactions</h3>
              <div className="table-container">
                <table>
                  <thead>
                    <tr>
                      <th>Date</th>
                      <th>Type</th>
                      <th>Description</th>
                      <th>Status</th>
                      <th>Amount</th>
                    </tr>
                  </thead>
                  <tbody>
                    {dashboardData?.recentTransactions?.map(tx => (
                      <tr key={tx.id}>
                        <td>{new Date(tx.transactionDate).toLocaleDateString()}</td>
                        <td style={{fontWeight: 'bold', color: tx.type === 'CREDIT' ? 'green' : 'red'}}>
                           {tx.type}
                        </td>
                        <td>{tx.description}</td>
                        <td><span className="status-badge verified">{tx.status}</span></td>
                        <td style={{fontWeight: 'bold'}}>₹{tx.amount}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>

            <div className="chart-container">
              <h3>🌧️ Recent Claims</h3>
              <div className="table-container">
                <table>
                  <thead>
                    <tr>
                      <th>Date</th>
                      <th>App</th>
                      <th>Details</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {dashboardData?.recentClaims?.map(claim => (
                      <tr key={claim.id}>
                        <td>{new Date(claim.requestDate).toLocaleDateString()}</td>
                        <td><span style={{fontWeight: 'bold'}}>{claim.appName}</span></td>
                        <td>{claim.complaintType} - {claim.location}</td>
                        <td><span className={getStatusClass(claim.status)}>{claim.status}</span></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Withdraw Modal */}
      {showWithdrawModal && (
        <div className="modal" onClick={() => setShowWithdrawModal(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <h2>Withdraw Funds</h2>
            <form onSubmit={handleWithdraw}>
              <div>
                <label style={{display: 'block', marginBottom: '10px', fontWeight: 'bold'}}>
                  Amount (Minimum ₹100.00)
                </label>
                <input
                  type="number"
                  placeholder="Enter amount"
                  value={withdrawAmount}
                  onChange={(e) => setWithdrawAmount(e.target.value)}
                  required
                  min="100"
                  max={dashboardData?.walletBalance}
                  style={{width: '100%'}}
                />
              </div>
              {dashboardData?.walletBalance < 100 && (
                <p style={{color: 'red', fontSize: '12px', marginTop: '10px'}}>
                  Your balance (₹{dashboardData?.walletBalance}) is too low to withdraw.
                </p>
              )}
              <div className="modal-buttons">
                <button type="submit" className="btn-primary" disabled={dashboardData?.walletBalance < 100}>Confirm Withdraw</button>
                <button type="button" className="btn-secondary" onClick={() => setShowWithdrawModal(false)}>Cancel</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default CustomerPage;