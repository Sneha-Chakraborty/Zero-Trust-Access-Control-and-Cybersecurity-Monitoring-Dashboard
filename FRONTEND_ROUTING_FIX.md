# Frontend Routing Fix

This version fixes the issue where sidebar links and logout required browser refresh.

## What changed

1. Added `AuthContext` so login/logout updates React state immediately.
2. Replaced old manual localStorage-only logout with state-based logout.
3. Added `ProtectedRoute` for authenticated pages.
4. Replaced `Link` with `NavLink`.
5. Added route remounting through `main key={pathname}` to force page content refresh on route change.
6. Added safer table/data handling to avoid blank screens if an API returns an error.

## Run

Keep backend running, then:

```bat
cd frontend
npm install
npm run dev
```
