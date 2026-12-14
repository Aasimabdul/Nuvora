import React from "react";
import { createRoot } from "react-dom/client";
import App from "./App";
import "./styles.css";

type BoundaryState = { error: Error | null };

class AppErrorBoundary extends React.Component<React.PropsWithChildren, BoundaryState> {
  state: BoundaryState = { error: null };

  static getDerivedStateFromError(error: Error): BoundaryState {
    return { error };
  }

  componentDidCatch(error: Error, info: React.ErrorInfo) {
    console.error("Nuvora UI failed to render", error, info.componentStack);
  }

  render() {
    if (this.state.error) {
      return (
        <main role="alert" className="fatal-error">
          <div className="fatal-error-mark">N</div>
          <h1>Nuvora couldn't open this screen</h1>
          <p>The app hit an unexpected interface error. You can reload the window to try again.</p>
          <button onClick={() => window.location.reload()}>Reload Nuvora</button>
        </main>
      );
    }
    return this.props.children;
  }
}

createRoot(document.getElementById("root")!).render(
  <React.StrictMode>
    <AppErrorBoundary>
      <App />
    </AppErrorBoundary>
  </React.StrictMode>
);
