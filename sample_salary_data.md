# Sample Excel File Format

Create an Excel file with the following structure for testing the salary tracker:

## File Structure
- **File Name**: `salary_data.xlsx`
- **Sheets**: One sheet per year (e.g., "2021", "2022", "2023")

## Column Headers
| Column | Description | Example |
|--------|-------------|---------|
| Company | Company name | Tech Corp |
| Fixed CTC | Base salary amount | 100000 |
| Variable | Variable/bonus amount | 10000 |
| Deductions | Tax and other deductions | 15000 |
| Currency | Currency code | USD |
| Notes | Additional notes | Annual bonus |

## Sample Data (Sheet: 2023)
```
| Company    | Fixed CTC | Variable | Deductions | Currency | Notes |
|------------|-----------|----------|------------|----------|-------|
| Tech Corp  | 100000    | 10000    | 15000      | USD      |       |
| Startup Inc| 80000     | 20000    | 12000      | USD      |       |
```

## Sample Data (Sheet: 2022)
```
| Company    | Fixed CTC | Variable | Deductions | Currency | Notes |
|------------|-----------|----------|------------|----------|-------|
| Tech Corp  | 90000     | 8000     | 13000      | USD      |       |
| Old Corp   | 75000     | 5000     | 11000      | USD      |       |
```

## Instructions
1. Create a new Excel file
2. Create sheets for each year (2021, 2022, 2023, etc.)
3. Add the column headers as shown above
4. Fill in your salary data
5. Save as `.xlsx` format
6. Upload through the web interface at `http://localhost:8080`

## Supported Currencies
- USD (US Dollar)
- EUR (Euro)
- GBP (British Pound)
- INR (Indian Rupee)
- AED (UAE Dirham)
- CAD (Canadian Dollar)
- AUD (Australian Dollar)
- JPY (Japanese Yen)
- SGD (Singapore Dollar)
- CHF (Swiss Franc)
