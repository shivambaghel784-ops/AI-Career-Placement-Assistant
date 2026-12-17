import { useEffect, useState } from "react";
import { Target, TrendingUp } from "lucide-react";
import api from "../services/api";

function ApplicationsCount() {
  const [count, setCount] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(false);

  useEffect(() => {
    api.get("/placements/student/4")
      .then((response) => {
        const applications = response.data;

        setCount(
          Array.isArray(applications) ? applications.length : 0
        );
      })
      .catch((err) => {
        console.error("Placement API error:", err);
        setError(true);
      })
      .finally(() => {
        setLoading(false);
      });
  }, []);

  return (
    <div className="stat-card">
      <div className="stat-top">
        <div className="stat-icon green">
          <Target size={21} />
        </div>

        <TrendingUp size={19} className="stat-arrow" />
      </div>

      <p className="stat-title">Applications</p>

      <h2>
        {loading ? "Loading..." : error ? "--" : count}
      </h2>

      <span className="stat-change">
        {error ? "Unable to load applications" : "Tracked applications"}
      </span>
    </div>
  );
}

export default ApplicationsCount;