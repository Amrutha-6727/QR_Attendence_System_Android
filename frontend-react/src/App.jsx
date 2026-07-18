import React, { useEffect, useState } from "react";
import { LoginPage } from "./components/LoginPage";
import { StudentLogin } from "./components/StudentLogin";
import { AdminLogin } from "./components/AdminLogin";
import { StudentDashboard } from "./components/StudentDashboard";
import { AdminDashboard } from "./components/AdminDashboard";

export const pages = {
  login: "login",
  studentLogin: "student-login",
  studentScanner: "student-scanner",
  adminLogin: "admin-login",
  adminDashboard: "admin-dashboard",
};

const PAGE_THEME = {
  [pages.login]: "theme-auth",
  [pages.studentLogin]: "theme-auth",
  [pages.adminLogin]: "theme-auth",
  [pages.studentScanner]: "theme-student",
  [pages.adminDashboard]: "theme-admin",
};

const CENTERED_LAYOUT = new Set([
  pages.login,
  pages.studentLogin,
  pages.adminLogin,
  pages.studentScanner,
]);

function resolvePageFromHash() {
  const hash = window.location.hash.replace(/^#/, "");
  if (hash === pages.studentLogin) return pages.studentLogin;
  if (hash === pages.studentScanner) return pages.studentScanner;
  if (hash === pages.adminLogin) return pages.adminLogin;
  if (hash === pages.adminDashboard) return pages.adminDashboard;
  // Landing page: role selection (empty hash, #login, or unknown routes)
  return pages.login;
}

function App() {
  const [page, setPage] = useState(resolvePageFromHash);
  const [adminToken, setAdminToken] = useState(
    () => window.localStorage.getItem("adminToken") || "",
  );
  useEffect(() => {
    const syncFromHash = () => setPage(resolvePageFromHash());
    window.addEventListener("hashchange", syncFromHash);
    return () => window.removeEventListener("hashchange", syncFromHash);
  }, []);

  useEffect(() => {
    const nextHash = page === pages.login ? "" : `#${page}`;
    if (window.location.hash !== nextHash) {
      window.location.hash = nextHash;
    }
  }, [page]);

  const go = (nextPage) => setPage(nextPage);
  const theme = PAGE_THEME[page] || "theme-auth";
  const layoutClass = CENTERED_LAYOUT.has(page)
    ? "layout-centered"
    : page === pages.adminDashboard
      ? "layout-admin"
      : "";

  return (
    <div className={`app-shell ${theme} ${layoutClass}`}>
      <main
        className={`main-grid ${page === pages.adminDashboard ? "full-width" : ""}`}
      >
        {page === pages.login && (
          <LoginPage
            onSelectStudent={() => go(pages.studentLogin)}
            onSelectAdmin={() => go(pages.adminLogin)}
          />
        )}
        {page === pages.studentLogin && (
          <StudentLogin
            onContinue={() => go(pages.studentScanner)}
            onBack={() => go(pages.login)}
            onLogout={() => go(pages.login)}
          />
        )}
        {page === pages.studentScanner && (
          <StudentDashboard
            onLogout={() => go(pages.login)}
          />
        )}
        {page === pages.adminLogin && (
          <AdminLogin
            onSuccess={(token) => {
              setAdminToken(token);
              go(pages.adminDashboard);
            }}
            onBack={() => go(pages.login)}
          />
        )}
        {page === pages.adminDashboard && (
          <AdminDashboard
            adminToken={adminToken}
            onRequireLogin={() => {
              window.localStorage.removeItem("adminToken");
              setAdminToken("");
              go(pages.login);
            }}
            onLogout={() => {
              window.localStorage.removeItem("adminToken");
              setAdminToken("");
              go(pages.login);
            }}
          />
        )}
      </main>
    </div>
  );
}

export default App;
