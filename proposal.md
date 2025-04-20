# Proposal

## 1. Preparing for Production

If I had more time to prepare this application for a production environment, I would focus on the following aspects:

- **Robust Validation and Error Handling**: Improve input validation on both frontend and backend to prevent invalid data submissions and handle API errors gracefully.
- **Testing**: Add comprehensive unit tests, integration tests, and end-to-end tests to ensure code reliability and catch regressions early.
- **Logging and Monitoring**: Integrate a logging framework (like Logback or SLF4J on the backend, and possibly Sentry for frontend) and set up monitoring tools (e.g., Prometheus + Grafana or New Relic) to observe system health and behavior.
- **Security Enhancements**: Implement proper authentication and authorization (e.g., OAuth2, JWT), input sanitization to prevent injection attacks, and HTTPS enforcement.
- **Performance Optimization**: Add database indexes where necessary, optimize API response times, and consider caching strategies for frequently accessed data.
- **Dockerization and CI/CD**: Containerize the app using Docker and configure CI/CD pipelines for automated testing, builds, and deployment (e.g., using GitHub Actions or Jenkins).
- **Environment Configurations**: Externalize configuration settings for easier deployment across multiple environments (dev, staging, prod) using tools like Spring Profiles.

---

## 2. Proposal to Keep Currency Rates Up-to-Date Using XE API

**Assumptions**:
- The XE API provides real-time and highly accurate exchange rates, sourced from central banks and financial data providers.
- The application only needs the latest exchange rates, not historical data.
- "Up-to-date" means the rates are refreshed within the last 5–15 minutes.

### Strategy 1: Scheduled Sync with XE API (Background Job)
- **Description**: Use a scheduled job (e.g., Spring Scheduler or cron) to pull the latest exchange rates from XE every 15 minutes or hourly and update the `Conversion` table.
- **Benefits**:
  - Ensures controlled and predictable API usage.
  - Keeps the exchange rate data refreshed without affecting user experience.
  - Easy to log, monitor, and retry on failure.
- **Drawbacks**:
  - Slight delay in updates (depends on schedule).
  - Risk of outdated data if the job fails and isn’t monitored.

### Strategy 2: On-Demand Fetch with Local Cache
- **Description**: Fetch from XE API when requested, only if local cache is older than 15 minutes, and cache the result for future requests.
- **Benefits**:
  - Delivers fresh data without a fixed interval.
  - Reduces unnecessary external calls via caching.
- **Drawbacks**:
  - First request may have higher latency.
  - Requires careful cache management.

### Strategy 3: Hybrid Approach
- **Description**: Combine scheduled background updates with on-demand fetching if cache is stale or background job failed.
- **Benefits**:
  - Balances data freshness with reliability.
  - Ensures fallback mechanisms are in place.
- **Drawbacks**:
  - Adds complexity to implementation.

### Strategy 4: Webhook Integration (If Supported by XE)
- **Description**: If XE offers a webhook to notify rate updates, consume it to update exchange rates in near real-time.
- **Benefits**:
  - Most real-time and efficient option.
  - Updates triggered only on change.
- **Drawbacks**:
  - Dependent on third-party support and webhook reliability.
  - Requires secure and resilient listener setup.

---

## 3. Reducing API Calls to `/api/currencies`

**Assumption**: Currency list changes rarely, but multiple frontend components may require it.

### Strategy 1: Frontend Context or State Management (React Context or Redux)
- **Description**: Fetch currencies once and store them in a global context or Redux store for use across components/pages.
- **Benefits**:
  - Reduces redundant API calls.
  - Centralized access and easy updates.
- **Drawbacks**:
  - Requires initial load and setup.
  - Global state needs to be kept in sync if list changes.

### Strategy 2: LocalStorage or SessionStorage Caching
- **Description**: Save currency list in browser storage after first API call, and reuse across sessions until explicitly invalidated.
- **Benefits**:
  - Persistent across reloads or tabs.
  - Reduces load time and API traffic.
- **Drawbacks**:
  - Risk of stale data if not refreshed regularly.
  - Needs versioning or timestamp for expiration.

### Strategy 3: Backend-Side CDN Caching or HTTP Cache Headers
- **Description**: Use CDN or HTTP cache headers (e.g., `Cache-Control`, `ETag`) to reduce API load while keeping data somewhat fresh.
- **Benefits**:
  - Transparent caching via browser or intermediary.
  - Easy to implement with proper headers.
- **Drawbacks**:
  - Less control over client cache invalidation.
  - Not as flexible as app-managed cache.

### Strategy 4: Static Build-Time Embedding (For Truly Static Lists)
- **Description**: Embed currencies into a static JSON file during build time if list is very unlikely to change.
- **Benefits**:
  - Zero runtime load or latency.
  - Fully decouples from backend.
- **Drawbacks**:
  - Requires rebuild on any list update.
  - Not suitable for dynamic or frequently changing lists.

---
