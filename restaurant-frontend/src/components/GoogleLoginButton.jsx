import { useEffect, useRef, useState } from "react";
import api from "../api/axios";
import { useNavigate } from "react-router-dom";

const GOOGLE_CLIENT_ID = import.meta.env.VITE_GOOGLE_CLIENT_ID;

export default function GoogleLoginButton() {
  const buttonRef = useRef(null);
  const navigate = useNavigate();
  const [error, setError] = useState("");

  useEffect(() => {
    const handleCredentialResponse = async (response) => {
      setError("");
      try {
        console.log("Google Response:", response);

        // response.credential is a JWT (Google ID token)
        const googleIdToken = response.credential;

        await api.post("/api/auth/google", {
          credential: googleIdToken,
        });

        console.log("Logged in via Google");
        navigate("/restaurant"); // redirect after login
      } catch (err) {
        console.error("Google login failed", err);
        const detail =
          err?.response?.data ||
          err?.message ||
          "Could not reach authentication server.";
        setError(`Google login failed: ${detail}`);
      }
    };

    const initializeGoogleButton = () => {
      if (!window.google?.accounts?.id || !buttonRef.current) {
        return false;
      }

      window.google.accounts.id.initialize({
        client_id: GOOGLE_CLIENT_ID,
        callback: handleCredentialResponse,
      });

      buttonRef.current.innerHTML = "";
      window.google.accounts.id.renderButton(buttonRef.current, {
        theme: "outline",
        size: "large",
        text: "continue_with",
        shape: "rectangular",
        width: 240,
      });
      return true;
    };

    if (initializeGoogleButton()) {
      return;
    }

    const intervalId = setInterval(() => {
      if (initializeGoogleButton()) {
        clearInterval(intervalId);
      }
    }, 100);

    return () => clearInterval(intervalId);
  }, [navigate]);

  return (
    <div>
      <div ref={buttonRef}></div>
      {error && <div style={{ color: "red", marginTop: "0.5rem" }}>{error}</div>}
    </div>
  );
}
