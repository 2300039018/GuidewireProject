import React from "react";
import { BrowserRouter as Router, Routes, Route } from "react-router-dom";

import LandingPage from "./pages/landingpage";
import AdminPage from "./pages/adminpage";
import CustomerPage from "./pages/customerpage";

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<LandingPage />} />
        <Route path="/admin" element={<AdminPage />} />
        <Route path="/home" element={<CustomerPage />} />
      </Routes>
    </Router>
  );
}

export default App;