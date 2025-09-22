# Personal Salary Tracker

A comprehensive Spring Boot application for managing personal salary history across multiple years, currencies, and companies. The system supports yearly updates, company switches, and provides currency-normalized insights into salary growth.

## Features

- 📊 **Excel Upload**: Upload salary data from Excel files with multi-year support
- 📈 **Salary Trends**: Visualize salary growth over time with interactive charts
- 🏢 **Company Comparison**: Compare average salaries across different companies
- 💱 **Multi-Currency Support**: Convert salaries to different base currencies
- 🔐 **Google OAuth2**: Secure authentication with Google login
- 📱 **Responsive Dashboard**: Modern, mobile-friendly web interface
- 🧪 **Comprehensive Testing**: Unit tests, integration tests, and test coverage

## Technology Stack

- **Backend**: Java 21, Spring Boot 3.5.6
- **Security**: Spring Security with Google OAuth2
- **Database**: H2 (in-memory) with JPA/Hibernate
- **Excel Processing**: Apache POI
- **Frontend**: HTML5, CSS3, JavaScript, Chart.js
- **Build Tool**: Gradle
- **Testing**: JUnit 5, Mockito

## API Endpoints

### Authentication
- `GET /login` - Login page with Google OAuth2
- `GET /dashboard` - Main dashboard

### Salary Management
- `POST /api/salaries/upload` - Upload Excel file with salary data
- `GET /api/salaries/{year}` - Get salary details for a specific year
- `GET /api/salaries/trend?baseCurrency=USD` - Get salary trend data for charts
- `GET /api/salaries/latest?baseCurrency=USD` - Get latest salary (current job)
- `PUT /api/salaries/{year}/hike` - Update salary with hike percentage
- `POST /api/salaries/switch` - Add new salary record for company switch
- `GET /api/salaries/compare?baseCurrency=USD` - Compare salaries across companies
- `GET /api/salaries` - Get all salary records

## Setup Instructions

### Prerequisites
- Java 21 or higher
- Gradle 7.0 or higher
- Google OAuth2 credentials

### 1. Clone the Repository
```bash
git clone <repository-url>
cd salary-tracker
```

### 2. Configure Google OAuth2
1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing one
3. Enable Google+ API
4. Create OAuth2 credentials
5. Add authorized redirect URIs:
   - `http://localhost:8080/login/oauth2/code/google`
   - `http://localhost:8080/oauth2/authorization/google`

### 3. Update Configuration
Update `src/main/resources/application.properties` with your Google OAuth2 credentials:
```properties
spring.security.oauth2.client.registration.google.client-id=YOUR_GOOGLE_CLIENT_ID
spring.security.oauth2.client.registration.google.client-secret=YOUR_GOOGLE_CLIENT_SECRET
```

### 4. Build and Run
```bash
# Build the project
./gradlew build

# Run the application
./gradlew bootRun
```

### 5. Access the Application
- Open your browser and go to `http://localhost:8080`
- Click "Sign in with Google" to authenticate
- Upload your salary Excel file and start tracking!

## Excel File Format

The application expects Excel files with the following structure:

### Sheet Naming
- Each sheet should represent a year (e.g., "2021", "2022", "2023")
- Sheet names should contain 4-digit year numbers

### Column Headers
The application automatically detects columns based on these keywords (case-insensitive):

| Column | Keywords | Description |
|--------|----------|-------------|
| Company | company, company name, employer | Company name |
| Fixed CTC | fixed ctc, fixed, base salary, ctc | Fixed salary component |
| Variable | variable, bonus, incentive | Variable salary component |
| Deductions | deductions, tax, pf, provident fund | Salary deductions |
| Currency | currency, curr | Currency code (USD, EUR, etc.) |
| Notes | notes, comments, remarks | Additional notes |

### Example Excel Structure
```
| Company    | Fixed CTC | Variable | Deductions | Currency | Notes |
|------------|-----------|----------|------------|----------|-------|
| Tech Corp  | 100000    | 10000    | 15000      | USD      |       |
| Startup Inc| 80000     | 20000    | 12000      | USD      |       |
```

## Database Schema

The application uses JPA entities with the following relationships:

- **User**: OAuth2 authenticated users
- **Company**: Company information
- **Salary**: Salary records with year, amounts, currency
- **SalaryComponent**: Detailed salary breakdown components

## Testing

### Run All Tests
```bash
./gradlew test
```

### Run Specific Test Classes
```bash
./gradlew test --tests "CurrencyConversionServiceTest"
./gradlew test --tests "SalaryServiceTest"
./gradlew test --tests "SalaryControllerTest"
```

### Run Integration Tests
```bash
./gradlew test --tests "*IntegrationTest"
```

## Development

### Project Structure
```
src/
├── main/
│   ├── java/com/lakshman/salary_tracker/
│   │   ├── config/          # Security and OAuth2 configuration
│   │   ├── controller/      # REST controllers
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── entity/         # JPA entities
│   │   ├── repository/     # JPA repositories
│   │   ├── service/        # Business logic services
│   │   └── SalaryTrackerApplication.java
│   └── resources/
│       ├── templates/      # HTML templates
│       └── application.properties
└── test/
    └── java/com/lakshman/salary_tracker/
        ├── controller/     # Controller tests
        ├── integration/    # Integration tests
        └── service/        # Service tests
```

### Key Features Implementation

1. **Excel Parsing**: Uses Apache POI to parse multi-sheet Excel files
2. **Currency Conversion**: Mock service with configurable exchange rates
3. **OAuth2 Integration**: Custom OAuth2 user service for Google authentication
4. **Chart Data**: RESTful APIs that return JSON data ready for Chart.js
5. **Responsive UI**: Modern dashboard with file upload and data visualization

## Configuration

### Environment Variables
You can override configuration using environment variables:
```bash
export GOOGLE_CLIENT_ID=your-client-id
export GOOGLE_CLIENT_SECRET=your-client-secret
```

### Database Console
Access H2 database console at: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:salary_tracker`
- Username: `sa`
- Password: `password`

## Troubleshooting

### Common Issues

1. **OAuth2 Authentication Fails**
   - Verify Google OAuth2 credentials are correct
   - Check redirect URIs in Google Cloud Console
   - Ensure the application is running on the correct port

2. **Excel Upload Fails**
   - Check file format (must be .xlsx or .xls)
   - Verify column headers match expected keywords
   - Ensure file size is under 10MB

3. **Database Issues**
   - H2 database is in-memory and resets on restart
   - Check H2 console for data verification
   - Verify JPA entity mappings

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For issues and questions:
1. Check the troubleshooting section
2. Review the test cases for usage examples
3. Create an issue in the repository

## Future Enhancements

- [ ] Real-time currency exchange rates API integration
- [ ] Advanced salary analytics and insights
- [ ] Export functionality (PDF reports, CSV)
- [ ] Mobile app development
- [ ] Multi-user support with admin panel
- [ ] Salary benchmarking with industry data