import React from "react";
import ReactDOM from "react-dom/client";
import "@fontsource-variable/inter";
import "@fontsource/jetbrains-mono/400.css";
import "./styles.css";
import { App } from "./App";
import { loadDesignPreview } from "./preview";
const isPreview =
  new URLSearchParams(location.search).get("preview") === "market";
if (isPreview) loadDesignPreview();
ReactDOM.createRoot(document.getElementById("root")!).render(
  <React.StrictMode>
    <App isPreview={isPreview} />
  </React.StrictMode>,
);
import "./shared/components/controls.css";
