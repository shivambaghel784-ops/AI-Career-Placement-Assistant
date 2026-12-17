import { useState } from "react";
import {
  Brain,
  Play,
  Send,
  MessageSquare,
  CheckCircle2,
  RotateCcw,
  LoaderCircle
} from "lucide-react";

import api from "../services/api";

function AIInterview() {
  const [topic, setTopic] = useState("Java");
  const [session, setSession] = useState(null);
  const [answer, setAnswer] = useState("");
  const [loading, setLoading] = useState(false);
  const [feedback, setFeedback] = useState(null);
  const [error, setError] = useState("");

  const [studentId] = useState(4);

  const startInterview = async () => {
    setLoading(true);
    setError("");
    setFeedback(null);
    setAnswer("");
    setSession(null);

    try {
      const response = await api.post("/interviews/start", {
        studentId,
        topic
      });

      setSession(response.data);
    } catch (err) {
      console.error(err);
      setError("Unable to start interview. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  const submitAnswer = async () => {
    if (!answer.trim()) {
      setError("Please enter your answer first.");
      return;
    }

    setLoading(true);
    setError("");

    try {
      const response = await api.post(
        `/interviews/${session.interviewId}/answer`,
        { answer }
      );

      const data = response.data;

      setFeedback(data);

      setSession((previous) => ({
        ...previous,
        ...data
      }));

      setAnswer("");
    } catch (err) {
      console.error(err);
      setError("Unable to submit answer. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  const resetInterview = () => {
    setSession(null);
    setFeedback(null);
    setAnswer("");
    setError("");
  };

  const isCompleted =
    session?.status?.toLowerCase() === "completed";

  return (
    <div style={styles.page}>

      <div style={styles.header}>
        <div style={styles.headerIcon}>
          <Brain size={28} />
        </div>

        <div>
          <h1 style={styles.title}>AI Mock Interview</h1>
          <p style={styles.subtitle}>
            Practice interviews and improve your technical skills with AI.
          </p>
        </div>
      </div>

      {!session && (
        <div style={styles.setupCard}>

          <h2 style={styles.heading}>
            Start Your Interview
          </h2>

          <p style={styles.muted}>
            Select a topic and let AI prepare your interview questions.
          </p>

          <label style={styles.label}>
            Select Interview Topic
          </label>

          <select
            value={topic}
            onChange={(e) => setTopic(e.target.value)}
            style={styles.select}
            disabled={loading}
          >
            <option value="Java">Java</option>
            <option value="Data Structures and Algorithms">
              Data Structures and Algorithms
            </option>
            <option value="DBMS">DBMS</option>
            <option value="Operating System">
              Operating System
            </option>
            <option value="Computer Networks">
              Computer Networks
            </option>
            <option value="JavaScript">JavaScript</option>
            <option value="HR Interview">HR Interview</option>
          </select>

          {error && (
            <p style={styles.error}>{error}</p>
          )}

          <button
            style={styles.primaryButton}
            onClick={startInterview}
            disabled={loading}
          >
            {loading ? (
              <>
                <LoaderCircle size={18} />
                Generating Questions...
              </>
            ) : (
              <>
                <Play size={18} />
                Start Interview
              </>
            )}
          </button>

          <p style={styles.note}>
            AI will generate 5 interview questions for your selected topic.
          </p>

        </div>
      )}

      {session && (
        <div style={styles.interviewCard}>

          <div style={styles.sessionHeader}>
            <div>
              <span style={styles.topicBadge}>{session.topic || topic}</span>
              <h2 style={styles.heading}>Interview Session</h2>
            </div>

            <button
              style={styles.resetButton}
              onClick={resetInterview}
            >
              <RotateCcw size={16} />
              New Interview
            </button>
          </div>

          <div style={styles.progressArea}>
            <span>
              Question {session.questionNumber || 1} of{" "}
              {session.totalQuestions || 5}
            </span>

            <div style={styles.progressTrack}>
              <div
                style={{
                  ...styles.progressFill,
                  width: `${
                    ((session.questionNumber || 1) /
                      (session.totalQuestions || 5)) * 100
                  }%`
                }}
              />
            </div>
          </div>

          {isCompleted ? (
            <div style={styles.completedBox}>
              <CheckCircle2
                size={48}
                color="#16a36a"
              />

              <h2>Interview Completed!</h2>

              <p>
                Your total score:{" "}
                <strong>{session.totalScore ?? feedback?.totalScore ?? 0}</strong>
              </p>

              <button
                style={styles.primaryButton}
                onClick={resetInterview}
              >
                Start Another Interview
              </button>
            </div>
          ) : (
            <>
              <div style={styles.questionBox}>
                <div style={styles.questionIcon}>
                  <MessageSquare size={20} />
                </div>

                <div>
                  <span style={styles.questionLabel}>
                    AI INTERVIEWER
                  </span>

                  <h3 style={styles.question}>
                    {session.question || "Question loading..."}
                  </h3>
                </div>
              </div>

              {feedback && (
                <div style={styles.feedbackBox}>
                  <h3>AI Feedback</h3>

                  {feedback.answerScore !== undefined && (
                    <p>
                      Answer Score:{" "}
                      <strong>{feedback.answerScore}/10</strong>
                    </p>
                  )}

                  <p>
                    {feedback.feedback}
                  </p>

                  {feedback.suggestion && (
                    <p>
                      <strong>Suggestion:</strong>{" "}
                      {feedback.suggestion}
                    </p>
                  )}

                  <p>
                    Total Score:{" "}
                    <strong>{feedback.totalScore}</strong>
                  </p>
                </div>
              )}

              <label style={styles.label}>
                Your Answer
              </label>

              <textarea
                value={answer}
                onChange={(e) => setAnswer(e.target.value)}
                placeholder="Type your interview answer here..."
                style={styles.textarea}
                rows={6}
                disabled={loading}
              />

              {error && (
                <p style={styles.error}>{error}</p>
              )}

              <button
                style={styles.primaryButton}
                onClick={submitAnswer}
                disabled={loading || isCompleted}
              >
                {loading ? (
                  <>
                    <LoaderCircle size={18} />
                    Evaluating Answer...
                  </>
                ) : (
                  <>
                    <Send size={18} />
                    Submit Answer
                  </>
                )}
              </button>

            </>
          )}

        </div>
      )}

    </div>
  );
}

const styles = {
  page: {
    padding: "25px",
    maxWidth: "1000px",
    margin: "0 auto",
    color: "#20243a"
  },
  header: {
    display: "flex",
    alignItems: "center",
    gap: "15px",
    marginBottom: "28px"
  },
  headerIcon: {
    width: "55px",
    height: "55px",
    borderRadius: "14px",
    background: "#eee9ff",
    color: "#765bd6",
    display: "grid",
    placeItems: "center"
  },
  title: {
    fontSize: "25px",
    margin: "0 0 7px"
  },
  subtitle: {
    fontSize: "13px",
    color: "#8b90a3",
    margin: 0
  },
  setupCard: {
    background: "white",
    padding: "30px",
    border: "1px solid #eceef4",
    borderRadius: "15px",
    maxWidth: "650px"
  },
  interviewCard: {
    background: "white",
    padding: "30px",
    border: "1px solid #eceef4",
    borderRadius: "15px"
  },
  heading: {
    fontSize: "19px",
    margin: "0 0 9px"
  },
  muted: {
    fontSize: "12px",
    color: "#9297a9",
    marginBottom: "25px"
  },
  label: {
    display: "block",
    fontSize: "13px",
    fontWeight: "600",
    marginBottom: "10px"
  },
  select: {
    width: "100%",
    padding: "13px",
    border: "1px solid #e2e4ed",
    borderRadius: "9px",
    marginBottom: "22px",
    background: "white",
    fontSize: "13px"
  },
  primaryButton: {
    display: "flex",
    alignItems: "center",
    justifyContent: "center",
    gap: "9px",
    padding: "13px 20px",
    background: "#7160d7",
    color: "white",
    border: "none",
    borderRadius: "9px",
    fontWeight: "600",
    fontSize: "13px",
    cursor: "pointer",
    marginTop: "20px"
  },
  note: {
    fontSize: "11px",
    color: "#9297a9",
    marginTop: "15px"
  },
  error: {
    color: "#dc4444",
    fontSize: "12px"
  },
  sessionHeader: {
    display: "flex",
    alignItems: "center",
    justifyContent: "space-between",
    gap: "12px",
    flexWrap: "wrap"
  },
  topicBadge: {
    display: "inline-block",
    background: "#eee9ff",
    color: "#765bd6",
    padding: "6px 11px",
    borderRadius: "20px",
    fontSize: "11px",
    marginBottom: "10px"
  },
  resetButton: {
    display: "flex",
    alignItems: "center",
    gap: "7px",
    padding: "9px 12px",
    background: "#f3f3f8",
    border: "none",
    borderRadius: "8px",
    cursor: "pointer"
  },
  progressArea: {
    margin: "25px 0"
  },
  progressTrack: {
    height: "7px",
    background: "#ececf4",
    borderRadius: "10px",
    overflow: "hidden",
    marginTop: "10px"
  },
  progressFill: {
    height: "100%",
    background: "#7965df",
    borderRadius: "10px",
    transition: "width 0.3s"
  },
  questionBox: {
    display: "flex",
    alignItems: "flex-start",
    gap: "15px",
    background: "#f7f6ff",
    padding: "22px",
    borderRadius: "12px",
    marginBottom: "25px"
  },
  questionIcon: {
    color: "#765bd6"
  },
  questionLabel: {
    fontSize: "10px",
    color: "#806ce0",
    fontWeight: "700",
    letterSpacing: "1px"
  },
  question: {
    fontSize: "17px",
    lineHeight: "1.6",
    marginTop: "10px"
  },
  textarea: {
    width: "100%",
    padding: "15px",
    border: "1px solid #e2e4ed",
    borderRadius: "10px",
    resize: "vertical",
    fontFamily: "inherit",
    fontSize: "13px",
    boxSizing: "border-box",
    outlineColor: "#7965df"
  },
  feedbackBox: {
    background: "#effaf4",
    border: "1px solid #d5f0df",
    padding: "18px",
    borderRadius: "10px",
    marginBottom: "22px",
    fontSize: "13px",
    lineHeight: "1.7"
  },
  completedBox: {
    textAlign: "center",
    padding: "40px 10px"
  }
};

export default AIInterview;