import { useEffect, useState } from "react";
import { BriefcaseBusiness, TrendingUp } from "lucide-react";
import api from "../services/api";

function JobsMatched() {
  const [jobCount, setJobCount] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(false);

  useEffect(() => {
    api.get("/jobs/recommend/4")
      .then((response) => {
        const jobs = response.data;
        setJobCount(Array.isArray(jobs) ? jobs.length : 0);
      })
      .catch((err) => {
        console.error("Job recommendation API error:", err);
        setError(true);
      })
      .finally(() => {
        setLoading(false);
      });
  }, []);

  return (
    <div className="stat-card">
      <div className="stat-top">
        <div className="stat-icon blue">
          <BriefcaseBusiness size={21} />
        </div>
        <TrendingUp size={19} className="stat-arrow" />
      </div>

      <p className="stat-title">Jobs Matched</p>

      <h2>
        {loading
          ? "Loading..."
          : error
            ? "--"
            : jobCount}
      </h2>

      <span className="stat-change">
        {error ? "Unable to load jobs" : "Recommended jobs"}
      </span>
    </div>
  );
}

export default JobsMatched;