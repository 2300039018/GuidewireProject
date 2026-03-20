import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import "../pagescss/landingpage.css";

function LandingPage() {
  const navigate = useNavigate();

  // POPUPS STATE
  const [showLogin, setShowLogin] = useState(false);
  const [showSignup, setShowSignup] = useState(false);
  const [showForgotPassword, setShowForgotPassword] = useState(false);
  const [isVerifyingOtp, setIsVerifyingOtp] = useState(false);

  // FORM DATA STATE
  const [loginData, setLoginData] = useState({
    username: "",
    password: "",
  });

  const [signupData, setSignupData] = useState({
    name: "",
    username: "",
    phone: "",
    password: "",
    retypePassword: "",
  });

  const [forgotData, setForgotData] = useState({
    email: "",
    phone: "",
  });

  const [otpData, setOtpData] = useState({ otp: "" });

  // ERRORS STATE
  const [loginErrors, setLoginErrors] = useState({});
  const [signupErrors, setSignupErrors] = useState({});
  const [forgotErrors, setForgotErrors] = useState({});
  const [otpErrors, setOtpErrors] = useState({});

  // PASSWORD VALIDATION STATE
  const [passwordValidations, setPasswordValidations] = useState({
    length: false,
    uppercase: false,
    lowercase: false,
    number: false,
    special: false,
    match: false,
  });

  // TOAST STATE
  const [toast, setToast] = useState({
    show: false,
    message: "",
    type: "",
  });

  // SHOW TOAST NOTIFICATION
  const showToast = (message, type) => {
    setToast({ show: true, message, type });
    setTimeout(() => {
      setToast({ show: false, message: "", type: "" });
    }, 3000);
  };

  // RESET FORMS WHEN POPUPS CLOSE
  useEffect(() => {
    if (!showLogin) {
      setLoginData({ username: "", password: "" });
      setLoginErrors({});
    }
    if (!showSignup) {
      setSignupData({
        name: "",
        username: "",
        phone: "",
        password: "",
        retypePassword: "",
      });
      setSignupErrors({});
      setPasswordValidations({
        length: false,
        uppercase: false,
        lowercase: false,
        number: false,
        special: false,
        match: false,
      });
      setIsVerifyingOtp(false); // Reset to signup view
      setOtpData({ otp: "" });
      setOtpErrors({});
    }
    if (!showForgotPassword) {
      setForgotData({ email: "", phone: "" });
      setForgotErrors({});
    }
  }, [showLogin, showSignup, showForgotPassword]);

  // INPUT HANDLERS
  const handleLoginChange = (e) => {
    setLoginData({ ...loginData, [e.target.name]: e.target.value });
    // Clear error for this field
    if (loginErrors[e.target.name]) {
      setLoginErrors({ ...loginErrors, [e.target.name]: "" });
    }
  };

  const handleSignupChange = (e) => {
    const newData = { ...signupData, [e.target.name]: e.target.value };
    setSignupData(newData);

    // Clear error for this field
    if (signupErrors[e.target.name]) {
      setSignupErrors({ ...signupErrors, [e.target.name]: "" });
    }

    // Validate password in real-time
    if (e.target.name === "password" || e.target.name === "retypePassword") {
      validatePassword(
        e.target.name === "password" ? e.target.value : signupData.password,
        e.target.name === "retypePassword" ? e.target.value : signupData.retypePassword
      );
    }
  };

  const handleForgotChange = (e) => {
    setForgotData({ ...forgotData, [e.target.name]: e.target.value });
    // Clear error for this field
    if (forgotErrors[e.target.name]) {
      setForgotErrors({ ...forgotErrors, [e.target.name]: "" });
    }
  };

  const handleVerifyChange = (e) => {
    setOtpData({ ...otpData, [e.target.name]: e.target.value });
    if (otpErrors[e.target.name]) {
      setOtpErrors({ ...otpErrors, [e.target.name]: "" });
    }
  };

  // PASSWORD VALIDATION FUNCTION
  const validatePassword = (password, retypePassword) => {
    setPasswordValidations({
      length: password.length >= 6 && password.length <= 15,
      uppercase: /[A-Z]/.test(password),
      lowercase: /[a-z]/.test(password),
      number: /[0-9]/.test(password),
      special: true, // Backend doesn't require special characters
      match: password === retypePassword && password !== "",
    });
  };

  // VALIDATION FUNCTIONS
  const validateLogin = () => {
    const errors = {};
    if (!loginData.username.trim()) errors.username = "Username is required";
    if (!loginData.password) errors.password = "Password is required";
    return errors;
  };

  const validateSignup = () => {
    const errors = {};

    if (!signupData.name.trim()) errors.name = "Full name is required";
    
    if (!signupData.username.trim()) errors.username = "Username is required";
    else if (signupData.username.length < 3) errors.username = "Username must be at least 3 characters";
    
    if (!signupData.phone) errors.phone = "Phone number is required";
    else if (!/^\d{10}$/.test(signupData.phone)) errors.phone = "Phone must be 10 digits";
    
    if (!signupData.password) {
      errors.password = "Password is required";
    } else {
      const isValid = Object.values(passwordValidations).every(v => v === true);
      if (!isValid) errors.password = "Password does not meet requirements";
    }
    
    if (signupData.password !== signupData.retypePassword) {
      errors.retypePassword = "Passwords do not match";
    }
    
    return errors;
  };

  const validateForgot = () => {
    const errors = {};
    
    if (!forgotData.email && !forgotData.phone) {
      errors.general = "Either email or phone number is required";
    }
    
    if (forgotData.email && !/\S+@\S+\.\S+/.test(forgotData.email)) {
      errors.email = "Invalid email format";
    }
    
    if (forgotData.phone && !/^\d{10}$/.test(forgotData.phone)) {
      errors.phone = "Phone must be 10 digits";
    }
    
    return errors;
  };

  // API CALLS
  const handleLogin = async () => {
    const errors = validateLogin();
    if (Object.keys(errors).length > 0) {
      setLoginErrors(errors);
      return showToast("Please fill all required fields", "error");
    }

    try {
      const res = await fetch("http://localhost:8080/api/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(loginData),
      });

      const data = await res.json();

      if (data.status === "success") {
        if (data.userId) {
          localStorage.setItem("userId", data.userId);
        }
        showToast("Login successful! Redirecting...", "success");

        setTimeout(() => {
          if (data.role && data.role === "admin") {
            navigate("/admin");
          } else {
            navigate("/home");
          }
        }, 1500);
      } else {
        showToast(data.message || "Login failed", "error");
      }
    } catch (err) {
      console.error(err);
      showToast("Network error. Please try again.", "error");
    }
  };

  const handleSignup = async () => {
    const errors = validateSignup();
    if (Object.keys(errors).length > 0) {
      setSignupErrors(errors);
      return showToast("Please fix the errors in the form", "error");
    }

    try {
      const res = await fetch("http://localhost:8080/api/auth/signup", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(signupData),
      });

      const data = await res.json();

      if (data.status === "success") {
        showToast("Signup successful! OTP: " + data.otp, "success");
        setTimeout(() => {
          setIsVerifyingOtp(true);
        }, 1500);
      } else {
        showToast(data.message || "Signup failed", "error");
      }
    } catch (err) {
      console.error(err);
      showToast("Network error. Please try again.", "error");
    }
  };

  const handleVerify = async () => {
    if (!otpData.otp.trim()) {
      setOtpErrors({ otp: "OTP is required" });
      return;
    }
    try {
      const res = await fetch(`http://localhost:8080/api/auth/verify?otp=${otpData.otp}`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(signupData),
      });
      const data = await res.json();
      if (data.status === "success") {
        showToast("Verification successful! You can now login.", "success");
        setTimeout(() => {
          setShowSignup(false);
          setShowLogin(true);
        }, 2000);
      } else {
        showToast(data.message || "Verification failed", "error");
      }
    } catch (err) {
      console.error(err);
      showToast("Network error. Please try again.", "error");
    }
  };

  const handleForgotPassword = async () => {
    const errors = validateForgot();
    if (Object.keys(errors).length > 0) {
      setForgotErrors(errors);
      return showToast(errors.general || "Please provide valid information", "error");
    }

    try {
      const res = await fetch("http://localhost:8080/api/auth/forgot-password", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(forgotData),
      });

      const data = await res.json();

      if (res.ok) {
        showToast("Reset link sent to your email/phone!", "success");
        setTimeout(() => {
          setShowForgotPassword(false);
        }, 2000);
      } else {
        showToast(data || "Failed to send reset link", "error");
      }
    } catch (err) {
      console.error(err);
      showToast("Network error. Please try again.", "error");
    }
  };

  // SWITCH BETWEEN POPUPS
  const switchToLogin = () => {
    setShowSignup(false);
    setShowForgotPassword(false);
    setShowLogin(true);
  };

  const switchToSignup = () => {
    setShowLogin(false);
    setShowForgotPassword(false);
    setShowSignup(true);
  };

  const switchToForgot = () => {
    setShowLogin(false);
    setShowSignup(false);
    setShowForgotPassword(true);
  };

  return (
    <div className="container">
      {/* TOAST NOTIFICATION */}
      {toast.show && (
        <div className={`toast ${toast.type}`}>
          <span className="toast-message">{toast.message}</span>
          <span className="toast-close" onClick={() => setToast({ show: false })}>
            ×
          </span>
        </div>
      )}

      {/* NAVIGATION BAR */}
      <nav className="navbar">
        <div className="logo-section">
          <span className="logo-icon">⚡</span>
          <h2>
            SECURE<span>LIFE</span>
          </h2>
        </div>
        <div className="nav-buttons">
          <button onClick={() => setShowLogin(true)}>LOGIN</button>
          <button onClick={() => setShowSignup(true)}>SIGN UP</button>
        </div>
      </nav>

      {/* HERO SECTION */}
      <div className="hero">
        <h1>
          Insurance <span>Simplified.</span>
        </h1>
        <p>
          Protecting what matters most with transparent, reliable coverage.
          Join thousands of satisfied customers who trust us with their future.
        </p>
        <div className="cta-buttons">
          <button className="cta-primary" onClick={() => setShowSignup(true)}>
            GET STARTED
          </button>
          <button className="cta-secondary" onClick={() => setShowLogin(true)}>
            EXISTING USER
          </button>
        </div>
      </div>

      {/* AGENCY IMAGE SECTION */}
      <div className="agency-section">
        <div className="agency-content">
          <h2>Trust Your Future To Professionals</h2>
          <p>
            We are a leading insurance agency providing top-tier protection for your family, business, and assets. 
            Our team of seasoned professionals is dedicated to finding the perfect coverage tailored to your unique needs.
          </p>
          <button className="cta-biscuit" onClick={() => setShowSignup(true)}>Learn More</button>
        </div>
        <div className="agency-image">
          <img src="https://images.unsplash.com/photo-1556761175-4b46a572b786?auto=format&fit=crop&q=80" alt="Insurance Agency Professional Team" />
        </div>
      </div>

      {/* STATS SECTION */}
      <div className="stats">
        <div className="stat-item">
          <div className="stat-number">50K+</div>
          <div className="stat-label">Happy Customers</div>
        </div>
        <div className="stat-item">
          <div className="stat-number">98%</div>
          <div className="stat-label">Claim Success</div>
        </div>
        <div className="stat-item">
          <div className="stat-number">24/7</div>
          <div className="stat-label">Support</div>
        </div>
      </div>

      {/* FEATURES SECTION */}
      <div className="features">
        <div className="feature-card">
          <span className="feature-icon">🏥</span>
          <h3>Health Insurance</h3>
          <p>
            Comprehensive health coverage with cashless treatment at 5000+
            hospitals nationwide.
          </p>
        </div>
        <div className="feature-card">
          <span className="feature-icon">🏠</span>
          <h3>Property Insurance</h3>
          <p>
            Protect your home and assets with our tailored property insurance
            solutions.
          </p>
        </div>
        <div className="feature-card">
          <span className="feature-icon">🚗</span>
          <h3>Vehicle Insurance</h3>
          <p>
            Complete protection for your vehicles with zero depreciation
            options.
          </p>
        </div>
        <div className="feature-card">
          <span className="feature-icon">👴</span>
          <h3>Life Insurance</h3>
          <p>
            Secure your family's future with our flexible life coverage plans.
          </p>
        </div>
      </div>

      {/* TESTIMONIALS SECTION */}
      <div className="testimonials">
        <h2>
          What Our <span>Clients Say</span>
        </h2>
        <div className="testimonial-grid">
          <div className="testimonial-card">
            <p className="testimonial-text">
              "The claim process was incredibly smooth. Got my health insurance
              claim settled in just 3 days."
            </p>
            <div className="testimonial-author">Rajesh Kumar</div>
            <div className="testimonial-title">Policyholder since 2020</div>
          </div>
          <div className="testimonial-card">
            <p className="testimonial-text">
              "Excellent customer service and transparent policies. Highly
              recommend for life insurance."
            </p>
            <div className="testimonial-author">Priya Sharma</div>
            <div className="testimonial-title">Policyholder since 2019</div>
          </div>
          <div className="testimonial-card">
            <p className="testimonial-text">
              "Best decision to insure my car with SecureLife. Great coverage
              at affordable premiums."
            </p>
            <div className="testimonial-author">Amit Patel</div>
            <div className="testimonial-title">Policyholder since 2021</div>
          </div>
        </div>
      </div>

      {/* LOGIN POPUP */}
      {showLogin && (
        <div className="popup">
          <div className="popup-content">
            <div className="popup-header">
              <h2>LOGIN</h2>
              <span className="close" onClick={() => setShowLogin(false)}>
                ×
              </span>
            </div>

            <div className="form-group">
              <label>USERNAME / PHONE</label>
              <input
                type="text"
                name="username"
                value={loginData.username}
                onChange={handleLoginChange}
                className={loginErrors.username ? "error" : ""}
                placeholder="Enter your username or phone"
              />
              {loginErrors.username && (
                <span className="error-message">{loginErrors.username}</span>
              )}
            </div>

            <div className="form-group">
              <label>PASSWORD</label>
              <input
                type="password"
                name="password"
                value={loginData.password}
                onChange={handleLoginChange}
                className={loginErrors.password ? "error" : ""}
                placeholder="Enter your password"
              />
              {loginErrors.password && (
                <span className="error-message">{loginErrors.password}</span>
              )}
            </div>

            <button onClick={handleLogin}>LOGIN</button>

            <div className="auth-links">
              <a onClick={switchToForgot}>Forgot password?</a>
              <a onClick={switchToSignup}>New user? Create account</a>
            </div>
          </div>
        </div>
      )}

      {/* SIGNUP POPUP */}
      {showSignup && (
        <div className="popup">
          <div className="popup-content">
            <div className="popup-header">
              <h2>{isVerifyingOtp ? "VERIFY OTP" : "CREATE ACCOUNT"}</h2>
              <span className="close" onClick={() => setShowSignup(false)}>
                ×
              </span>
            </div>

            {!isVerifyingOtp ? (
              <>
                <div className="form-group">
                  <label>FULL NAME</label>
                  <input
                    type="text"
                    name="name"
                    value={signupData.name}
                    onChange={handleSignupChange}
                    className={signupErrors.name ? "error" : ""}
                    placeholder="Enter your full name"
                  />
                  {signupErrors.name && (
                    <span className="error-message">{signupErrors.name}</span>
                  )}
                </div>

                <div className="form-group">
                  <label>USERNAME</label>
                  <input
                    type="text"
                    name="username"
                    value={signupData.username}
                    onChange={handleSignupChange}
                    className={signupErrors.username ? "error" : ""}
                    placeholder="Choose a username"
                  />
                  {signupErrors.username && (
                    <span className="error-message">{signupErrors.username}</span>
                  )}
                </div>

                <div className="form-group">
                  <label>PHONE NUMBER</label>
                  <input
                    type="text"
                    name="phone"
                    value={signupData.phone}
                    onChange={handleSignupChange}
                    className={signupErrors.phone ? "error" : ""}
                    placeholder="10 digit mobile number"
                  />
                  {signupErrors.phone && (
                    <span className="error-message">{signupErrors.phone}</span>
                  )}
                </div>

                <div className="form-group">
                  <label>PASSWORD</label>
                  <input
                    type="password"
                    name="password"
                    value={signupData.password}
                    onChange={handleSignupChange}
                    className={signupErrors.password ? "error" : ""}
                    placeholder="Create a password"
                  />
                </div>

                <div className="form-group">
                  <label>RETYPE PASSWORD</label>
                  <input
                    type="password"
                    name="retypePassword"
                    value={signupData.retypePassword}
                    onChange={handleSignupChange}
                    className={signupErrors.retypePassword ? "error" : ""}
                    placeholder="Retype your password"
                  />
                  {signupErrors.retypePassword && (
                    <span className="error-message">
                      {signupErrors.retypePassword}
                    </span>
                  )}
                </div>

                {/* PASSWORD REQUIREMENTS */}
                {signupData.password && (
                  <div className="password-requirements">
                    <p className={passwordValidations.length ? "valid" : "invalid"}>
                      ✓ At least 6-15 characters
                    </p>
                    <p className={passwordValidations.uppercase ? "valid" : "invalid"}>
                      ✓ One uppercase letter
                    </p>
                    <p className={passwordValidations.lowercase ? "valid" : "invalid"}>
                      ✓ One lowercase letter
                    </p>
                    <p className={passwordValidations.number ? "valid" : "invalid"}>
                      ✓ One number
                    </p>
                    <p className={passwordValidations.match ? "valid" : "invalid"}>
                      ✓ Passwords match
                    </p>
                  </div>
                )}

                {signupErrors.password && (
                  <span className="error-message">{signupErrors.password}</span>
                )}

                <button onClick={handleSignup}>SIGN UP</button>

                <div className="auth-links">
                  <a onClick={switchToLogin}>Already have an account? Login</a>
                </div>
              </>
            ) : (
              <>
                <p style={{ marginBottom: "25px", color: "#666", fontSize: "14px", lineHeight: "1.5" }}>
                  Please enter the OTP shown in your signup notification.
                </p>

                <div className="form-group">
                  <label>ENTER OTP</label>
                  <input
                    type="text"
                    name="otp"
                    value={otpData.otp}
                    onChange={handleVerifyChange}
                    className={otpErrors.otp ? "error" : ""}
                    placeholder="6-digit code"
                  />
                  {otpErrors.otp && (
                    <span className="error-message">{otpErrors.otp}</span>
                  )}
                </div>

                <button onClick={handleVerify}>VERIFY</button>

                <div className="auth-links">
                  <a onClick={() => setIsVerifyingOtp(false)}>Back to Sign Up form</a>
                </div>
              </>
            )}
          </div>
        </div>
      )}

      {/* FORGOT PASSWORD POPUP */}
      {showForgotPassword && (
        <div className="popup">
          <div className="popup-content">
            <div className="popup-header">
              <h2>RESET PASSWORD</h2>
              <span className="close" onClick={() => setShowForgotPassword(false)}>
                ×
              </span>
            </div>

            <p style={{ marginBottom: "25px", color: "#666", fontSize: "14px" }}>
              Enter your email or phone number to receive a password reset link
            </p>

            <div className="form-group">
              <label>EMAIL ADDRESS</label>
              <input
                type="email"
                name="email"
                value={forgotData.email}
                onChange={handleForgotChange}
                className={forgotErrors.email ? "error" : ""}
                placeholder="Enter your email"
              />
              {forgotErrors.email && (
                <span className="error-message">{forgotErrors.email}</span>
              )}
            </div>

            <div className="form-group">
              <label>PHONE NUMBER</label>
              <input
                type="text"
                name="phone"
                value={forgotData.phone}
                onChange={handleForgotChange}
                className={forgotErrors.phone ? "error" : ""}
                placeholder="Enter your phone number"
              />
              {forgotErrors.phone && (
                <span className="error-message">{forgotErrors.phone}</span>
              )}
            </div>

            {forgotErrors.general && (
              <span className="error-message">{forgotErrors.general}</span>
            )}

            <button onClick={handleForgotPassword}>SEND RESET LINK</button>

            <div className="auth-links">
              <a onClick={switchToLogin}>Back to Login</a>
            </div>
          </div>
        </div>
      )}

      {/* FOOTER */}
      <footer className="footer">
        <div className="footer-content">
          <div className="footer-section">
            <h4>ABOUT</h4>
            <a href="#">Company</a>
            <a href="#">Careers</a>
            <a href="#">Press</a>
          </div>
          <div className="footer-section">
            <h4>PRODUCTS</h4>
            <a href="#">Life Insurance</a>
            <a href="#">Health Insurance</a>
            <a href="#">Vehicle Insurance</a>
            <a href="#">Property Insurance</a>
          </div>
          <div className="footer-section">
            <h4>SUPPORT</h4>
            <a href="#">Contact Us</a>
            <a href="#">FAQs</a>
            <a href="#">Claims</a>
            <a href="#">Policy Documents</a>
          </div>
          <div className="footer-section">
            <h4>LEGAL</h4>
            <a href="#">Privacy Policy</a>
            <a href="#">Terms of Use</a>
            <a href="#">Disclaimer</a>
          </div>
        </div>
        <div className="footer-bottom">
          © 2024 SecureLife Insurance. All rights reserved.
        </div>
      </footer>
    </div>
  );
}

export default LandingPage;