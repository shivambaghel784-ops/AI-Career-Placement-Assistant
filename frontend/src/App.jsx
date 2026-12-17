import { useState, useEffect } from "react";

import {
  LayoutDashboard,
  FileText,
  BriefcaseBusiness,
  MessageSquare,
  ClipboardList,
  UserRound,
  Bell,
  Brain,
  Search,
  Menu,
  TrendingUp,
  Target,
  Clock,
  ArrowUpRight,
  CheckCircle2,
  CircleAlert
} from "lucide-react";

import api from "./services/api";
import JobsMatched from "./components/JobsMatched";
import ApplicationsCount from "./components/ApplicationsCount";
import AIInterview from "./components/AIInterview";
import InterviewHistory from "./components/InterviewHistory";

import "./App.css";

function App() {
  const [activePage, setActivePage] = useState("Dashboard");
  const [sidebarOpen, setSidebarOpen] = useState(true);

  const [students, setStudents] = useState([]);
  const [apiStatus, setApiStatus] = useState("Checking...");
  const [errorMessage, setErrorMessage] = useState("");

  // Fetch student information
  useEffect(() => {
    api.get("/students")
      .then((response) => {
        const data = response.data;

        setStudents(Array.isArray(data) ? data : []);
        setApiStatus("Connected");
        setErrorMessage("");
      })
      .catch((error) => {
        console.error("Student API error:", error);
        setApiStatus("Connection failed");
        setErrorMessage("Unable to load student information.");
      });
  }, []);

  const studentName =
    students.length > 0
      ? students[0].fullName || students[0].name || "Student"
      : "Student";

  // Sidebar menu
  const menuItems = [
    { name: "Dashboard", icon: LayoutDashboard },
    { name: "Resume Analyzer", icon: FileText },
    { name: "AI Mock Interview", icon: MessageSquare },
    { name: "Interview History", icon: Brain },
    { name: "Job Recommendations", icon: BriefcaseBusiness },
    { name: "Placement Tracker", icon: ClipboardList },
    { name: "My Profile", icon: UserRound }
  ];

  // Dashboard statistics
  const stats = [
    {
      title: "Resume Score",
      value: "82/100",
      change: "Latest analysis",
      icon: FileText,
      color: "purple"
    },
    {
      title: "Jobs Matched",
      value: "12",
      change: "Recommended jobs",
      icon: BriefcaseBusiness,
      color: "blue"
    },
    {
      title: "Interviews",
      value: "5",
      change: "Practice sessions",
      icon: MessageSquare,
      color: "orange"
    },
    {
      title: "Applications",
      value: "8",
      change: "Tracked applications",
      icon: Target,
      color: "green"
    }
  ];

  // Recent activities
  const activities = [
    {
      title: "Resume Analysis Completed",
      detail: "Your resume analysis is available",
      time: "Recent",
      icon: CheckCircle2,
      color: "green"
    },
    {
      title: "New Job Recommendations",
      detail: "Explore jobs matching your skills",
      time: "Recent",
      icon: BriefcaseBusiness,
      color: "blue"
    },
    {
      title: "Mock Interview",
      detail: "Continue improving your interview skills",
      time: "Recent",
      icon: MessageSquare,
      color: "purple"
    }
  ];

  return (
    <div className="app-container">

      {/* Sidebar */}
      <aside className={`sidebar ${sidebarOpen ? "" : "sidebar-closed"}`}>

        <div className="brand">
          <div className="brand-icon">AI</div>

          {sidebarOpen && (
            <span>
              Career<span className="brand-highlight">Pilot</span>
            </span>
          )}
        </div>

        <div className="menu-heading">MENU</div>

        <nav className="navigation">
          {menuItems.map((item) => {
            const Icon = item.icon;

            return (
              <button
                key={item.name}
                className={`nav-item ${
                  activePage === item.name ? "active" : ""
                }`}
                onClick={() => setActivePage(item.name)}
                title={item.name}
              >
                <Icon size={19} />

                {sidebarOpen && (
                  <span>{item.name}</span>
                )}
              </button>
            );
          })}
        </nav>

        <div className="sidebar-bottom">
          <div className="help-card">

            {sidebarOpen && (
              <>
                <div className="help-icon">?</div>

                <h4>Need Help?</h4>

                <p>
                  Get support for your career journey.
                </p>

                <button
                  onClick={() => alert("Support section coming soon!")}
                >
                  Contact Support
                </button>
              </>
            )}

          </div>

          <p className="sidebar-version">
            {sidebarOpen ? "CareerPilot v1.0" : "v1.0"}
          </p>
        </div>

      </aside>

      {/* Main Content */}
      <main className="main-content">

        {/* Topbar */}
        <header className="topbar">

          <div className="topbar-left">

            <button
              className="icon-button"
              onClick={() => setSidebarOpen(!sidebarOpen)}
            >
              <Menu size={22} />
            </button>

            <div className="breadcrumb">
              Pages / <strong>{activePage}</strong>
            </div>

          </div>

          <div className="topbar-right">

            <div className="search-box">
              <Search size={17} />
              <input placeholder="Search anything..." />
            </div>

            <button
              className="icon-button notification"
              onClick={() => alert("You are all caught up!")}
            >
              <Bell size={20} />
              <span></span>
            </button>

            <div className="profile-avatar">
              {studentName.charAt(0).toUpperCase()}
            </div>

            <div className="profile-info">
              <strong>{studentName}</strong>
              <small>CS Student</small>
            </div>

          </div>

        </header>

        {/* Dashboard Content */}
        <section className="dashboard-content">

          {/* Welcome Section */}
          <div className="welcome-section">

            <div>

              <p className="welcome-label">
                YOUR CAREER JOURNEY STARTS HERE
              </p>

              <h1>
                Welcome back, {studentName}! 👋
              </h1>

              <p className="welcome-description">
                Track your progress, improve your skills
                and get ready for your dream job.
              </p>

              <p className="welcome-description">
                Backend Status: {apiStatus}
              </p>

              {errorMessage && (
                <p className="welcome-description">
                  {errorMessage}
                </p>
              )}

            </div>

            <div className="welcome-decoration">
              <div className="decoration-circle">✦</div>
            </div>

          </div>

          {activePage === "Dashboard" ? (

            <>

              {/* Overview */}
              <div className="section-heading">

                <div>
                  <h2>Overview</h2>
                  <p>
                    Here is your career progress at a glance.
                  </p>
                </div>

                <span className="date-label">
                  December 2026
                </span>

              </div>

              {/* Statistics Cards */}
              <div className="stats-grid">

                {stats.map((stat) => {

                  if (stat.title === "Jobs Matched") {
                    return (
                      <JobsMatched key={stat.title} />
                    );
                  }

                  if (stat.title === "Applications") {
                    return (
                      <ApplicationsCount key={stat.title} />
                    );
                  }

                  const Icon = stat.icon;

                  return (
                    <div
                      className="stat-card"
                      key={stat.title}
                    >

                      <div className="stat-top">

                        <div className={`stat-icon ${stat.color}`}>
                          <Icon size={21} />
                        </div>

                        <ArrowUpRight
                          size={19}
                          className="stat-arrow"
                        />

                      </div>

                      <p className="stat-title">
                        {stat.title}
                      </p>

                      <h2>{stat.value}</h2>

                      <span className="stat-change">
                        <TrendingUp size={14} />
                        {stat.change}
                      </span>

                    </div>
                  );
                })}

              </div>

              {/* Progress and Quick Actions */}
              <div className="content-grid">

                <div className="panel progress-panel">

                  <div className="panel-heading">

                    <div>
                      <h3>Career Readiness</h3>
                      <p>Your overall preparation progress</p>
                    </div>

                    <Target size={21} />

                  </div>

                  <div className="progress-score">

                    <div>
                      <h2>72%</h2>
                      <p>Overall readiness</p>
                    </div>

                    <div className="progress-circle">
                      <span>72%</span>
                    </div>

                  </div>

                  <div className="progress-bar">
                    <div style={{ width: "72%" }}></div>
                  </div>

                  <p className="progress-note">
                    <TrendingUp size={16} />
                    Keep learning to improve your career readiness.
                  </p>

                </div>

                <div className="panel quick-panel">

                  <div className="panel-heading">

                    <div>
                      <h3>Quick Actions</h3>
                      <p>Continue your preparation</p>
                    </div>

                  </div>

                  <button
                    className="quick-action"
                    onClick={() => setActivePage("Resume Analyzer")}
                  >

                    <div className="quick-icon purple">
                      <FileText size={20} />
                    </div>

                    <div>
                      <strong>Analyze Resume</strong>
                      <small>Improve your resume score</small>
                    </div>

                    <ArrowUpRight size={18} />

                  </button>

                  <button
                    className="quick-action"
                    onClick={() => setActivePage("AI Mock Interview")}
                  >

                    <div className="quick-icon blue">
                      <MessageSquare size={20} />
                    </div>

                    <div>
                      <strong>Start Mock Interview</strong>
                      <small>Practice your interview skills</small>
                    </div>

                    <ArrowUpRight size={18} />

                  </button>

                  <button
                    className="quick-action"
                    onClick={() => setActivePage("Job Recommendations")}
                  >

                    <div className="quick-icon green">
                      <BriefcaseBusiness size={20} />
                    </div>

                    <div>
                      <strong>Explore Jobs</strong>
                      <small>Find matching opportunities</small>
                    </div>

                    <ArrowUpRight size={18} />

                  </button>

                </div>

              </div>

              {/* Recent Activity */}
              <div className="panel activity-panel">

                <div className="panel-heading">

                  <div>
                    <h3>Recent Activity</h3>
                    <p>Your latest career activities</p>
                  </div>

                  <button
                    className="view-all"
                    onClick={() => setActivePage("Placement Tracker")}
                  >
                    View all
                  </button>

                </div>

                {activities.map((activity) => {
                  const Icon = activity.icon;

                  return (
                    <div
                      className="activity-item"
                      key={activity.title}
                    >

                      <div className={`activity-icon ${activity.color}`}>
                        <Icon size={19} />
                      </div>

                      <div className="activity-details">
                        <strong>{activity.title}</strong>
                        <p>{activity.detail}</p>
                      </div>

                      <span className="activity-time">
                        <Clock size={14} />
                        {activity.time}
                      </span>

                    </div>
                  );
                })}

              </div>

            </>

          ) : activePage === "AI Mock Interview" ? (
    <AIInterview />
) : activePage === "Interview History" ? (
    <InterviewHistory />
) : (
    <div className="panel coming-soon">

              <div className="coming-icon">
                <CircleAlert size={32} />
              </div>

              <h2>{activePage}</h2>

              <p>
                This section will be connected to your
                Spring Boot backend in the next development step.
              </p>

              <button
                onClick={() => setActivePage("Dashboard")}
              >
                Back to Dashboard
              </button>

            </div>

          )}

          <footer className="footer">
            © 2026 CareerPilot. Built for your career growth.
          </footer>

        </section>

      </main>

    </div>
  );
}

export default App;