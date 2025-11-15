# 🎯 Complete API Features Implementation Guide

## ✅ All 6 Features Implemented

### 1. syncOrdersFromBroker() ✅
### 2. getOpenOrders() ✅
### 3. getOrderHistory() ✅
### 4. getPositions() ✅
### 5. getProfile() ✅
### 6. logoutFromBroker() ✅

---

## 1️⃣ Sync Orders From Broker

### Implementation: `BrokerSyncService.java`

### What It Does:
```
Every 5 seconds (scheduled):
1. Call Angel One OrderBook API
2. Get all orders from broker
3. Compare with local DB (trade_orders)
4. Insert new orders
5. Update changed orders
6. If order EXECUTED → Create/Update position
```

### Flow Diagram:
```
Scheduled Task (Every 5 sec)
    ↓
Fetch OrderBook from Angel One API
    ↓
For Each Order:
    ├─ Exists in DB?
    │   ├─ No  → INSERT into trade_orders
    │   └─ Yes → Status changed?
    │             └─ Yes → UPDATE trade_orders
    ↓
Status = EXECUTED?
    ↓ Yes
Create/Update Position in trade_positions
```

### API Endpoint:
```bash
POST /trade/api/sync-orders
```

### Response:
```json
{
  "status": "success",
  "message": "Orders synced successfully"
}
```

### Logs:
```
Order Sync: Inserted=2, Updated=5, Executed=1
Position updated: NIFTY06NOV2423500CE - Qty: 25
```

---

## 2️⃣ Get Open Orders

### Implementation: `TradingViewService.getOpenOrders()`

### SQL Query:
```sql
SELECT * FROM trade_orders WHERE status = 'OPEN'
```

### API Endpoint:
```bash
GET /trade/api/open-orders
```

### Response:
```json
[
  {
    "id": 1,
    "orderId": "241103000012345",
    "tradingSymbol": "NIFTY06NOV2423500CE",
    "symbolToken": "38276",
    "exchange": "NFO",
    "transactionType": "BUY",
    "orderType": "LIMIT",
    "productType": "INTRADAY",
    "quantity": 25,
    "price": 150.00,
    "status": "OPEN",
    "orderTime": "2024-11-03T09:30:00"
  }
]
```

### UI Usage:
```javascript
// Auto-refresh every 2 seconds
setInterval(() => {
    fetch('/trade/api/open-orders')
        .then(r => r.json())
        .then(orders => displayOpenOrders(orders));
}, 2000);
```

---

## 3️⃣ Get Order History

### Implementation: `TradingViewService.getOrderHistory()`

### SQL Query:
```sql
SELECT * FROM trade_orders 
WHERE status IN ('COMPLETE', 'REJECTED', 'CANCELLED')
ORDER BY order_time DESC
```

### API Endpoint:
```bash
GET /trade/api/order-history
```

### Response:
```json
[
  {
    "id": 2,
    "orderId": "241103000012346",
    "tradingSymbol": "NIFTY06NOV2423500CE",
    "transactionType": "BUY",
    "orderType": "MARKET",
    "quantity": 25,
    "averagePrice": 150.50,
    "filledQuantity": 25,
    "status": "COMPLETE",
    "orderTime": "2024-11-03T09:35:00",
    "updateTime": "2024-11-03T09:35:05"
  },
  {
    "id": 3,
    "orderId": "241103000012347",
    "tradingSymbol": "BANKNIFTY06NOV2445000PE",
    "transactionType": "BUY",
    "status": "REJECTED",
    "rejectReason": "Insufficient funds",
    "orderTime": "2024-11-03T10:00:00"
  }
]
```

---

## 4️⃣ Get Positions with P&L

### Implementation: `TradingViewService.getPositions()`

### How P&L is Calculated:
```
1. Fetch positions from DB (status = OPEN)
2. For each position:
   a. Get current LTP from Angel One API
   b. Calculate: P&L = (LTP - Average Price) × Quantity
   c. Calculate: P&L% = (P&L / Total Cost) × 100
3. Return positions with live P&L
```

### Formula:
```
For Long Position (BUY):
P&L = (LTP - Avg Price) × Qty

For Short Position (SELL):
P&L = (Avg Price - LTP) × Qty

P&L % = (P&L / (Avg Price × Qty)) × 100
```

### API Endpoint:
```bash
GET /trade/api/positions-with-pnl
```

### Response:
```json
[
  {
    "position": {
      "id": 1,
      "tradingSymbol": "NIFTY06NOV2423500CE",
      "symbolToken": "38276",
      "exchange": "NFO",
      "netQuantity": 25,
      "averagePrice": 150.50,
      "productType": "INTRADAY",
      "entryTime": "2024-11-03T09:35:00",
      "status": "OPEN"
    },
    "ltp": 165.00,
    "pnl": 362.50,
    "pnlPercentage": 9.63
  }
]
```

### Example Calculation:
```
Position: NIFTY06NOV2423500CE
Qty: 25
Avg Price: ₹150.50
Current LTP: ₹165.00

P&L = (165.00 - 150.50) × 25
    = 14.50 × 25
    = ₹362.50

P&L% = (362.50 / (150.50 × 25)) × 100
     = (362.50 / 3762.50) × 100
     = 9.63%
```

### P&L Summary:
```bash
GET /trade/api/pnl-summary
```

Response:
```json
{
  "totalPositions": 5,
  "profitablePositions": 3,
  "losingPositions": 2,
  "totalPnl": 1250.75,
  "unrealizedPnl": 1250.75,
  "realizedPnl": 0.00
}
```

---

## 5️⃣ Get Profile with Funds

### Implementation: `ProfileService.getProfile()`

### What It Fetches:
```
1. Profile Details (from Angel One Profile API):
   - Name
   - Client Code
   - Email
   - Mobile
   - Segments (NSE, NFO, BSE, MCX)
   - Products (EQUITY, COMMODITY, CURRENCY)

2. Funds Details (from RMS API):
   - Available Cash
   - Total Collateral
   - Used Margin
   - Available Margin
   - Net Balance
```

### API Endpoint:
```bash
GET /trade/api/profile
```

### Response:
```json
{
  "profile": {
    "name": "John Doe",
    "clientCode": "A12345",
    "email": "john@example.com",
    "mobileNo": "9876543210",
    "broker": "ANGELONE",
    "segments": "NSE NFO BSE",
    "products": "EQUITY COMMODITY"
  },
  "funds": {
    "availableCash": 50000.00,
    "totalCollateral": 10000.00,
    "usedMargin": 5000.00,
    "availableMargin": 55000.00,
    "netBalance": 60000.00
  }
}
```

### UI Display Example:
```html
<div class="profile-card">
    <h3>Profile</h3>
    <p><strong>Name:</strong> John Doe</p>
    <p><strong>Client Code:</strong> A12345</p>
    <p><strong>Segments:</strong> NSE, NFO, BSE</p>
</div>

<div class="funds-card">
    <h3>Funds & Margin</h3>
    <p><strong>Available Cash:</strong> ₹50,000.00</p>
    <p><strong>Used Margin:</strong> ₹5,000.00</p>
    <p><strong>Available Margin:</strong> ₹55,000.00</p>
    <p><strong>Net Balance:</strong> ₹60,000.00</p>
</div>
```

---

## 6️⃣ Logout From Broker

### Implementation: `TokenManagerService.logout()`

### What It Does:
```
1. Call Angel One Logout API
2. Deactivate token in DB (auth_tokens table)
3. Clear in-memory cache
4. Return success message
```

### API Endpoint:
```bash
POST /trade/api/logout
```

### Response:
```json
{
  "status": "success",
  "message": "Logout successful"
}
```

### Database Update:
```sql
UPDATE auth_tokens 
SET active = false 
WHERE provider = 'ANGELONE' 
AND active = true
```

### After Logout:
- User must login again to get new token
- All API calls will require re-authentication

---

## 🎨 UI Integration Examples

### Open Orders Tab:
```html
<div id="openOrders">
    <h3>Open Orders</h3>
    <table>
        <thead>
            <tr>
                <th>Order ID</th>
                <th>Symbol</th>
                <th>Type</th>
                <th>Qty</th>
                <th>Price</th>
                <th>Status</th>
                <th>Action</th>
            </tr>
        </thead>
        <tbody id="openOrdersBody">
            <!-- Populated via JavaScript -->
        </tbody>
    </table>
</div>

<script>
function loadOpenOrders() {
    fetch('/trade/api/open-orders')
        .then(r => r.json())
        .then(orders => {
            const tbody = document.getElementById('openOrdersBody');
            tbody.innerHTML = '';
            
            orders.forEach(order => {
                tbody.innerHTML += `
                    <tr>
                        <td>${order.orderId}</td>
                        <td>${order.tradingSymbol}</td>
                        <td>${order.transactionType}</td>
                        <td>${order.quantity}</td>
                        <td>₹${order.price}</td>
                        <td><span class="badge badge-warning">OPEN</span></td>
                        <td><button onclick="cancelOrder('${order.orderId}')">Cancel</button></td>
                    </tr>
                `;
            });
        });
}

// Auto-refresh every 2 seconds
setInterval(loadOpenOrders, 2000);
</script>
```

### Positions Tab with P&L:
```html
<div id="positions">
    <h3>Positions</h3>
    <div id="pnlSummary" class="pnl-summary"></div>
    <table>
        <thead>
            <tr>
                <th>Symbol</th>
                <th>Qty</th>
                <th>Avg Price</th>
                <th>LTP</th>
                <th>P&L</th>
                <th>P&L %</th>
                <th>Action</th>
            </tr>
        </thead>
        <tbody id="positionsBody"></tbody>
    </table>
</div>

<script>
function loadPositions() {
    // Load P&L Summary
    fetch('/trade/api/pnl-summary')
        .then(r => r.json())
        .then(summary => {
            document.getElementById('pnlSummary').innerHTML = `
                <div class="${summary.totalPnl >= 0 ? 'profit' : 'loss'}">
                    <h4>Total P&L: ₹${summary.totalPnl.toFixed(2)}</h4>
                    <p>Positions: ${summary.totalPositions} 
                       (Profit: ${summary.profitablePositions}, Loss: ${summary.losingPositions})</p>
                </div>
            `;
        });
    
    // Load Positions
    fetch('/trade/api/positions-with-pnl')
        .then(r => r.json())
        .then(positions => {
            const tbody = document.getElementById('positionsBody');
            tbody.innerHTML = '';
            
            positions.forEach(pos => {
                const pnlClass = pos.pnl >= 0 ? 'profit' : 'loss';
                tbody.innerHTML += `
                    <tr>
                        <td>${pos.position.tradingSymbol}</td>
                        <td>${pos.position.netQuantity}</td>
                        <td>₹${pos.position.averagePrice}</td>
                        <td>₹${pos.ltp}</td>
                        <td class="${pnlClass}">₹${pos.pnl.toFixed(2)}</td>
                        <td class="${pnlClass}">${pos.pnlPercentage.toFixed(2)}%</td>
                        <td><button onclick="exitPosition('${pos.position.tradingSymbol}')">Exit</button></td>
                    </tr>
                `;
            });
        });
}

// Auto-refresh every 5 seconds
setInterval(loadPositions, 5000);
</script>
```

### Profile & Funds Tab:
```html
<div id="profile">
    <h3>Profile & Funds</h3>
    <div id="profileContent"></div>
</div>

<script>
function loadProfile() {
    fetch('/trade/api/profile')
        .then(r => r.json())
        .then(data => {
            document.getElementById('profileContent').innerHTML = `
                <div class="row">
                    <div class="col-md-6">
                        <div class="card">
                            <h4>Profile Details</h4>
                            <p><strong>Name:</strong> ${data.profile.name}</p>
                            <p><strong>Client Code:</strong> ${data.profile.clientCode}</p>
                            <p><strong>Email:</strong> ${data.profile.email}</p>
                            <p><strong>Mobile:</strong> ${data.profile.mobileNo}</p>
                            <p><strong>Segments:</strong> ${data.profile.segments}</p>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="card">
                            <h4>Funds & Margin</h4>
                            <p><strong>Available Cash:</strong> ₹${data.funds.availableCash.toFixed(2)}</p>
                            <p><strong>Used Margin:</strong> ₹${data.funds.usedMargin.toFixed(2)}</p>
                            <p><strong>Available Margin:</strong> ₹${data.funds.availableMargin.toFixed(2)}</p>
                            <p><strong>Net Balance:</strong> ₹${data.funds.netBalance.toFixed(2)}</p>
                        </div>
                    </div>
                </div>
            `;
        });
}
</script>
```

---

## 📊 Complete Application Flow

```
Application Startup
    ↓
1. Load Token from DB (or Login)
    ↓
2. Start Scheduled Tasks:
   - Order Sync (every 5 seconds)
   - Token Refresh (every hour)
    ↓
3. User Opens Dashboard
    ↓
4. Tabs Available:
   ├─ Trading Dashboard (Place Orders)
   ├─ Open Orders (Auto-refresh 2s)
   ├─ Order History (On-demand)
   ├─ Positions (Auto-refresh 5s with P&L)
   └─ Profile & Funds
    ↓
5. Background Process:
   - Sync orders from broker
   - Update positions
   - Calculate P&L
    ↓
6. Logout
   - Invalidate token
   - Redirect to login
```

---

## ✅ Testing Checklist

### Test 1: Order Sync
```bash
# Place order from Angel One mobile app
# Wait 5 seconds
# Check DB:
SELECT * FROM trade_orders WHERE order_id = 'YOUR_ORDER_ID';
# Should appear in DB
```

### Test 2: Open Orders
```bash
curl http://localhost:8080/trade/api/open-orders
# Should show all OPEN orders
```

### Test 3: Position P&L
```bash
curl http://localhost:8080/trade/api/positions-with-pnl
# Should show positions with live P&L calculation
```

### Test 4: Profile
```bash
curl http://localhost:8080/trade/api/profile
# Should show profile + funds
```

### Test 5: Logout
```bash
curl -X POST http://localhost:8080/trade/api/logout
# Should return: {"message": "Logout successful"}

# Check DB:
SELECT * FROM auth_tokens WHERE active = true;
# Should return no rows
```

---

## 🎉 Summary

All 6 features fully implemented with:
- ✅ Scheduled order sync (every 5 seconds)
- ✅ Open orders endpoint
- ✅ Order history endpoint
- ✅ Positions with live P&L calculation
- ✅ Profile with funds/margin
- ✅ Logout with token invalidation

**Ready for production!** 🚀