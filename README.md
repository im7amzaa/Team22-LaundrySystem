# Laundry Order Management & Tracking System (MVP - Stage 3)

## Overview
A Three-Tier Architecture backend implementation for managing laundry services, customer orders, electronic receipts, and revenue reports.

## Database Schema (Data Tier)
- `Users`: Stores Customer and Admin accounts.
- `Services`: Stores laundry items, service types, and unit prices.
- `Orders`: Stores order headers, dates, totals, and statuses.
- `Orders_items`: Stores line items and subtotals for each order.

## Setup & Execution
1. Install dependencies: `pip install -r requirements.txt`
2. Initialize the database: `python database.py`
3. Run the backend API server: `python app.py`
4. Run Unit Tests: `python test_backend.py`
