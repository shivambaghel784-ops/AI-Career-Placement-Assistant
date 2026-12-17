import { useEffect, useState } from "react";
import {
  Brain,
  Calendar,
  Trophy,
  Clock,
  RefreshCw,
  AlertCircle
} from "lucide-react";
import api from "../services/api";

function InterviewHistory() {
  const [interviews, setInterviews] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const studentId = 4;

  const fetchHistory = () => {
    setLoading(true);
    setError("");

    api.get(`/interviews/student/${studentId}`)
      .then((response) => {
        const data = response.data;
        setInterviews(Array.isArray(data) ? data : []);
      })
      .catch((err) => {
        console.error("Interview history error:", err);
        setError("Unable to load interview history.");
      })
      .finally(() => {
        setLoading(false);
      });
  };

  useEffect(() => {
    fetchHistory();
  }, []);

  const formatDate = (date) => {
    if (!date) return "Date unavailable";

    return new Date(date).toLocaleDateString("en-IN", {
      day: "numeric",
      month: "short",
      year: "numeric"
    });
  };

  return (
    <div className="panel">
      <div style={{
        display: "flex",
        justifyContent: "space-between",
        alignItems: "center",
        marginBottom: "24px",
        flexWrap: "wrap",
        gap: "12px"
      }}>
        <div>
          <h2>Interview History</h2>
          <p>Track your previous AI mock interviews and scores.</p>
        </div>

        <button onClick={fetchHistory}>
          <RefreshCw size={16} /> Refresh
        </button>
      </div>

      {loading ? (
        <p>Loading interview history...</p>
      ) : error ? (
        <div>
          <AlertCircle size={20} />
          <p>{error}</p>
          <button onClick={fetchHistory}>Try Again</button>
        </div>
      ) : interviews.length === 0 ? (
        <div style={{ textAlign: "center", padding: "40px 10px" }}>
          <Brain size={42} />
          <h3>No interviews found</h3>
          <p>Complete an AI mock interview to see your history here.</p>
        </div>
      ) : (
        <div style={{
          display: "grid",
          gridTemplateColumns: "repeat(auto-fit, minmax(240px, 1fr))",
          gap: "18px"
        }}>
          {interviews.map((item) => (
            <div
              key={item.id}
              style={{
                border: "1px solid #e5e7eb",
                borderRadius: "12px",
                padding: "20px",
                background: "#ffffff",
                color: "#222222"
              }}
            >
              <div style={{
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center"
              }}>
                <Brain size={25} color="#7555c9" />
                <span style={{
                  background: "#eee9ff",
                  color: "#6845b8",
                  padding: "5px 10px",
                  borderRadius: "20px",
                  fontSize: "12px"
                }}>
                  {item.status || "Completed"}
                </span>
              </div>

              <h3 style={{ marginTop: "18px" }}>
                {item.topic || "Technical Interview"}
              </h3>

              <p style={{ display: "flex", gap: "8px" }}>
                <Trophy size={17} />
                Score: {item.totalScore ?? 0}/50
              </p>

              <p style={{ display: "flex", gap: "8px" }}>
                <Calendar size={17} />
                {formatDate(item.createdAt)}
              </p>

              <p style={{ display: "flex", gap: "8px" }}>
                <Clock size={17} />
                Questions: {item.currentQuestionIndex ?? 0} / 5
              </p>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default InterviewHistory;