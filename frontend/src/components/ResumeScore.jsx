import { useEffect, useState } from "react";
import { FileText, TrendingUp } from "lucide-react";
import api from "../services/api";

function ResumeScore() {
  const [score, setScore] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    api.get("/resumes/student/4")
      .then((response) => {
        const analyses = response.data;

        if (Array.isArray(analyses) && analyses.length > 0) {
          setScore(analyses[0].score);
        } else {
          setScore(null);
        }
      })
      .catch((err) => {
        console.error("Resume API error:", err);
        setError("Resume data unavailable");
      })
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="stat-card">
      <div className="stat-top">
        <div className="stat-icon purple">
          <FileText size={21} />
        </div>
        <TrendingUp size={19} className="stat-arrow" />
      </div>

      <p className="stat-title">Resume Score</p>

      <h2>
        {loading
          ? "Loading..."
          : error
            ? "--"
            : score !== null
              ? `${score}/100`
              : "No Analysis"}
      </h2>

      <span className="stat-change">
        {error || (score !== null ? "Latest resume analysis" : "Upload your resume")}
      </span>
    </div>
  );
}

export default ResumeScore;