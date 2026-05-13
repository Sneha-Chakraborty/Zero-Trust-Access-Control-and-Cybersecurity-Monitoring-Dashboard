# API Endpoints

## Auth
- POST `/api/auth/register`
- POST `/api/auth/login`

## Users
- GET `/api/users`
- PUT `/api/users/{id}/block`
- PUT `/api/users/{id}/unblock`
- PUT `/api/users/{id}/roles`

## Devices
- GET `/api/devices`
- GET `/api/devices/user/{id}`
- POST `/api/devices/register`
- PUT `/api/devices/{id}/trust`
- PUT `/api/devices/{id}/block`

## Resources
- GET `/api/resources`
- POST `/api/resources`
- PUT `/api/resources/{id}`
- DELETE `/api/resources/{id}`

## Access
- POST `/api/access/request`
- POST `/api/access/verify-otp`
- GET `/api/access/all`
- GET `/api/access/my/{userId}`

## Alerts
- GET `/api/alerts`
- PUT `/api/alerts/{id}/status`

## Audit Logs
- GET `/api/audit-logs`

## Dashboard
- GET `/api/dashboard/stats`
