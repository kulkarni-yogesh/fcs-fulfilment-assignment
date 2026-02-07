# Case Study Scenarios to discuss

## Scenario 1: Cost Allocation and Tracking
**Situation**: The company needs to track and allocate costs accurately across different Warehouses and Stores. The costs include labor, inventory, transportation, and overhead expenses.

**Task**: Discuss the challenges in accurately tracking and allocating costs in a fulfillment environment. Think about what are important considerations for this, what are previous experiences that you have you could related to this problem and elaborate some questions and considerations

**Questions you may have and considerations:**
- **Challenges**: Accurately attributing shared or indirect costs (e.g. labour, transport, overhead) to specific Warehouses and Stores is difficult when resources are shared (e.g. same truck serving multiple locations). Defining consistent cost categories and allocation rules across the organisation, and aligning on timing (accrual vs cash, cut-off dates), is essential to avoid double-counting or gaps.
- **Considerations**: Define clear cost drivers and allocation keys (e.g. by volume, weight, square footage, or activity). Decide the right granularity (per location, per product, per order) and ensure an audit trail so allocations can be explained and reconciled. Agree who owns cost definitions and how they are updated.
- **Questions to gather**: How are costs currently captured (manual, ERP, spreadsheets)? What is the chart of accounts and how do fulfillment cost codes map to it? Are there shared cost pools (e.g. regional transport) and how should they be split? What reporting and compliance requirements (internal vs external) must the allocation support?

## Scenario 2: Cost Optimization Strategies
**Situation**: The company wants to identify and implement cost optimization strategies for its fulfillment operations. The goal is to reduce overall costs without compromising service quality.

**Task**: Discuss potential cost optimization strategies for fulfillment operations and expected outcomes from that. How would you identify, prioritize and implement these strategies?

**Questions you may have and considerations:**
- **Potential strategies**: Labour productivity (scheduling, standard times, cross-training); inventory optimization (reducing excess stock and obsolescence); transport consolidation and route optimisation; layout and process improvements to reduce handling; and targeted automation where ROI is clear. Service quality can be protected by defining SLAs and monitoring them alongside cost.
- **Identify & prioritise**: Use data (cost per unit, trends, benchmarks) and process mapping to find the largest cost drivers and inefficiencies. Prioritise by impact vs effort and strategic fit—e.g. quick wins (process tweaks, better utilisation) vs longer-term (automation, network redesign). Involve operations and finance so targets are realistic.
- **Implement**: Start with pilots or one location/segment; measure baseline and outcomes; then scale. Plan for change management and training so new ways of working stick. Revisit priorities as the business and data evolve.
- **Questions to gather**: What are the top 3–5 cost buckets today and how have they trended? What service-level targets (e.g. lead time, fill rate) are non-negotiable? Do we have benchmarks (internal or industry) to set improvement targets?

## Scenario 3: Integration with Financial Systems
**Situation**: The Cost Control Tool needs to integrate with existing financial systems to ensure accurate and timely cost data. The integration should support real-time data synchronization and reporting.

**Task**: Discuss the importance of integrating the Cost Control Tool with financial systems. What benefits the company would have from that and how would you ensure seamless integration and data synchronization?

**Questions you may have and considerations:**
- **Importance**: Integration gives a single source of truth for costs, supports timely P&L and management reporting, and helps meet audit and compliance needs. Real-time or near-real-time sync reduces manual re-keying and reconciliation and allows faster decision-making.
- **Benefits**: Accurate, consistent numbers across fulfillment and finance; automated period-end closing and reporting; better visibility for budgeting and variance analysis; and traceability from operational events to financial entries.
- **Seamless integration**: Align on master data (e.g. location codes, cost centres, accounts) and ownership. Use APIs or event-driven flows with clear contracts, idempotency, and error handling so duplicates and failures are manageable. Implement reconciliation and monitoring (e.g. daily checks, alerts) and agree SLAs for data freshness and support.
- **Questions to gather**: Which financial systems (ERP, GL, cost accounting) must we integrate with, and what are their APIs or export mechanisms? Who owns master data and what are the refresh cycles? What does “real-time” mean for the business (e.g. intraday vs end-of-day)? What reconciliation and audit requirements exist?

## Scenario 4: Budgeting and Forecasting
**Situation**: The company needs to develop budgeting and forecasting capabilities for its fulfillment operations. The goal is to predict future costs and allocate resources effectively.

**Task**: Discuss the importance of budgeting and forecasting in fulfillment operations and what would you take into account designing a system to support accurate budgeting and forecasting?

**Questions you may have and considerations:**
- **Importance**: Budgeting and forecasting allow the company to allocate resources in advance, set targets, and run variance analysis (actual vs budget/forecast). They support scenario planning (e.g. volume changes, new locations) and help avoid surprises in period-end results.
- **Design considerations**: Ensure historical cost and volume data is reliable and available at the right granularity (e.g. by warehouse, store, cost type). Choose drivers (volume, seasonality, inflation, one-off projects) and a cadence (annual budget, rolling forecast) that fit the business. Integrate with planning and reporting tools so forecasts are usable and comparable to actuals. Define ownership (who updates assumptions, who approves) and a simple process so the system stays relevant.
- **Questions to gather**: What is the current budgeting process (top-down, bottom-up, driver-based)? What time horizons (e.g. 12–24 months) and frequencies (monthly, quarterly) are needed? What drives fulfillment cost (volume, headcount, square footage, etc.) and do we have clean history to model it?

## Scenario 5: Cost Control in Warehouse Replacement
**Situation**: The company is planning to replace an existing Warehouse with a new one. The new Warehouse will reuse the Business Unit Code of the old Warehouse. The old Warehouse will be archived, but its cost history must be preserved.

**Task**: Discuss the cost control aspects of replacing a Warehouse. Why is it important to preserve cost history and how this relates to keeping the new Warehouse operation within budget?

**Questions you may have and considerations:**
- **Why preserve cost history**: When a Warehouse is replaced (same Business Unit Code, old one archived), keeping the old warehouse’s cost history allows comparison of old vs new performance, supports variance analysis (“are we within budget compared to the previous site?”), and provides a baseline for setting budgets and KPIs for the new warehouse. It also supports audit and compliance by retaining a clear record of what was spent under that business unit over time.
- **Relation to budget**: The new warehouse should have its own budget and targets. Historical data from the archived warehouse informs those targets (e.g. expected labour cost, utilities) and helps identify cost control priorities. Tracking actuals against the new budget from day one, while still being able to reference the archived history, keeps the new operation accountable and within planned spend.
- **Questions to gather**: How long must we retain archived warehouse cost history (compliance, internal policy)? Should the Cost Control Tool treat “replacement” as a single continuous business unit (same BU code) with a clear before/after split, or as two separate entities for reporting? Who approves the budget for the new warehouse and how do we baseline it (e.g. copy from old, zero-based, benchmark)?

## Instructions for Candidates
Before starting the case study, read the [BRIEFING.md](BRIEFING.md) to quickly understand the domain, entities, business rules, and other relevant details.

**Analyze the Scenarios**: Carefully analyze each scenario and consider the tasks provided. To make informed decisions about the project's scope and ensure valuable outcomes, what key information would you seek to gather before defining the boundaries of the work? Your goal is to bridge technical aspects with business value, bringing a high level discussion; no need to deep dive.
