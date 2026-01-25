cr# PostgreSQL Setup Guide for Digital Banking Service

## 🗄️ Database Migration: H2 → PostgreSQL

**Date**: January 12, 2026  
**Status**: ✅ Complete

---

## 📋 What Changed

### Before (H2)
```properties
spring.datasource.url=jdbc:h2:mem:digitalbanking
spring.datasource.driverClassName=org.h2.Driver
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
```

### After (PostgreSQL) ✅
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/digital_banking
spring.datasource.driverClassName=org.postgresql.Driver
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
```

---
#DataSourceSettings#
#LocalDataSource: postgres@localhost
#BEGIN#
<data-source source="LOCAL" name="postgres@localhost" uuid="3f5b7d4d-aa54-49ba-a006-0a28f9a109d3"><database-info product="" version="" jdbc-version="" driver-name="" driver-version="" dbms="POSTGRES"/><driver-ref>postgresql</driver-ref><synchronize>true</synchronize><jdbc-driver>org.postgresql.Driver</jdbc-driver><jdbc-url>jdbc:postgresql://localhost:5432/postgres</jdbc-url><secret-storage>master_key</secret-storage><user-name>postgres</user-name><schema-mapping/><working-dir>$ProjectFileDir$</working-dir></data-source>
#END#


## 🚀 Quick Setup (5 minutes)

### Step 1: Install PostgreSQL

#### Windows
1. Download from: https://www.postgresql.org/download/windows/
2. Run installer
3. Set password for `postgres` user: `postgres`
4. Accept default port: `5432`
5. Finish installation

#### macOS (using Homebrew)
```bash
brew install postgresql
brew services start postgresql
```

#### Linux (Ubuntu/Debian)
```bash
sudo apt-get install postgresql postgresql-contrib
sudo systemctl start postgresql
```

### Step 2: Create Database

```bash
# Connect to PostgreSQL
psql -U postgres

# Create database
CREATE DATABASE digital_banking;

# List databases
\l

# Exit
\q
```

**OR** using pgAdmin (GUI):
1. Open pgAdmin
2. Right-click "Databases"
3. Click "Create" → "Database"
4. Name: `digital_banking`
5. Click "Save"

### Step 3: Verify Connection

```bash
# Test connection
psql -U postgres -d digital_banking -h localhost
```

Should connect successfully. Type `\q` to exit.

### Step 4: Build & Run Application

```bash
# Navigate to project
cd C:\Users\TA927SJ\IdeaProjects\DigitalBanking

# Build
mvn clean install -DskipTests

# Run
mvn spring-boot:run
```

**Expected Output**:
```
Hibernate: create table receivers
...
Started DigitalBankingApplication
```

---

## 🔧 Configuration Details

### application.properties (Updated)

```properties
# PostgreSQL Connection
spring.datasource.url=jdbc:postgresql://localhost:5432/digital_banking
spring.datasource.driverClassName=org.postgresql.Driver
spring.datasource.username=postgres
spring.datasource.password=postgres

# Connection Pool
spring.datasource.hikari.maximum-pool-size=5
spring.datasource.hikari.minimum-idle=2

# Hibernate
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

### pom.xml (Updated)

**Removed**:
```xml
<!-- H2 Database -->
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>
```

**Added**:
```xml
<!-- PostgreSQL Database -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

---

## 📝 Default Configuration

### Database Connection
- **Host**: localhost
- **Port**: 5432
- **Database**: digital_banking
- **Username**: postgres
- **Password**: postgres

### Hibernate Settings
- **DDL Auto**: update (creates tables if missing, doesn't drop)
- **Show SQL**: true (logs SQL statements)
- **Format SQL**: true (pretty-prints SQL)

---

## 🎯 Connection Details

### For Development
```
JDBC URL: jdbc:postgresql://localhost:5432/digital_banking
Username: postgres
Password: postgres
Driver: org.postgresql.Driver
```

### For Testing
Update `application-test.properties` if needed:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/digital_banking_test
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### For Production
Update production configuration:
```properties
spring.datasource.url=jdbc:postgresql://prod-server:5432/digital_banking_prod
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

---

## ✅ Verification

### Check if PostgreSQL is Running

#### Windows
```bash
# Check service
sc query postgresql

# Or use pgAdmin connection test
```

#### macOS/Linux
```bash
# Check if running
psql --version

# Connect to test
psql -U postgres -d digital_banking
```

### Check Database Created
```bash
psql -U postgres -c "\l"
```

Look for `digital_banking` in the list.

### Check Tables Created
```bash
psql -U postgres -d digital_banking -c "\dt"
```

Should show:
```
       List of relations
 Schema | Name      | Type  | Owner
--------+-----------+-------+----------
 public | receivers | table | postgres
```

---

## 🔄 Switching Back to H2 (if needed)

If you need to revert to H2:

1. **Update pom.xml**:
```xml
<!-- Change PostgreSQL back to H2 -->
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>
```

2. **Update application.properties**:
```properties
spring.datasource.url=jdbc:h2:mem:digitalbanking
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop

spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

3. Rebuild and restart.

---

## 📊 H2 vs PostgreSQL Comparison

| Feature | H2 | PostgreSQL |
|---------|----|----|
| **Type** | In-memory | Local/Remote |
| **Persistence** | ❌ No | ✅ Yes |
| **Data Survives Restart** | ❌ No | ✅ Yes |
| **Perfect for** | Testing | Development/Production |
| **Setup** | ✅ None | ⏱️ 5 minutes |
| **Scalability** | Low | ✅ High |
| **Concurrency** | Low | ✅ High |
| **Production Ready** | ❌ No | ✅ Yes |

---

## 🚨 Troubleshooting

### Issue: Connection Refused
**Solution**:
1. Verify PostgreSQL is running
2. Check host and port (should be localhost:5432)
3. Verify database exists: `psql -U postgres -l`

### Issue: Authentication Failed
**Solution**:
1. Check username: `postgres`
2. Check password: `postgres` (default)
3. Reset password if needed:
```bash
psql -U postgres
ALTER USER postgres WITH PASSWORD 'postgres';
\q
```

### Issue: Database Does Not Exist
**Solution**:
```bash
psql -U postgres
CREATE DATABASE digital_banking;
\q
```

### Issue: Tables Not Created
**Solution**:
1. Check `spring.jpa.hibernate.ddl-auto=update` in properties
2. Check application startup logs
3. Verify Hibernate dialect: `PostgreSQLDialect`

### Issue: Port Already in Use
**Solution**:
```bash
# Find process using port 5432
lsof -i :5432

# Kill process (if needed)
kill -9 <PID>

# Or use different port in PostgreSQL config
```

---

## 📚 Files Modified

✅ **pom.xml**
- Replaced H2 with PostgreSQL driver

✅ **application.properties**
- Updated datasource configuration
- Changed Hibernate dialect
- Changed DDL strategy (create-drop → update)
- Removed H2 console configuration

---

## 🔍 Verify Installation

### Step 1: Check PostgreSQL Running
```bash
psql --version
# Output: psql (PostgreSQL) X.X.X
```

### Step 2: Check Database Exists
```bash
psql -U postgres -l | grep digital_banking
```

### Step 3: Check Connection
```bash
psql -U postgres -d digital_banking -h localhost
# Should connect successfully
```

### Step 4: Check Application Starts
```bash
cd C:\Users\TA927SJ\IdeaProjects\DigitalBanking
mvn spring-boot:run
# Should see: Started DigitalBankingApplication
```

### Step 5: Verify Tables Created
```bash
psql -U postgres -d digital_banking -c "\dt"
# Should show: receivers table
```

---

## 🎯 Next Steps

1. ✅ Install PostgreSQL (if not already installed)
2. ✅ Create database: `digital_banking`
3. ✅ Update configuration (DONE - already updated)
4. ✅ Build project: `mvn clean install`
5. ✅ Run application: `mvn spring-boot:run`
6. ✅ Test endpoints: http://localhost:8080/swagger-ui.html

---

## 📖 Useful PostgreSQL Commands

```bash
# Connect to database
psql -U postgres -d digital_banking

# List databases
\l

# List tables
\dt

# View table structure
\d receivers

# View data
SELECT * FROM receivers;

# Drop database (caution!)
DROP DATABASE digital_banking;

# Exit psql
\q
```

---

## 💡 Tips

1. **Keep PostgreSQL Running**: Set it to auto-start on boot
2. **Backup Data**: Regularly backup PostgreSQL data
3. **Monitor Connections**: Check active connections
4. **Tune Performance**: Adjust pool size based on load

---

## ✨ Benefits of PostgreSQL

✅ **Persistent Storage** - Data survives application restart  
✅ **Production Ready** - Used in enterprise systems  
✅ **Better Performance** - Optimized for real workloads  
✅ **Scalability** - Handles growth gracefully  
✅ **Reliability** - ACID compliance, transactions  
✅ **Security** - Built-in authentication, encryption  
✅ **Community** - Large, active community  

---

## 📞 Support

For PostgreSQL issues:
- Official Docs: https://www.postgresql.org/docs/
- Stack Overflow: Tag `postgresql`
- Community: https://www.postgresql.org/community/

For application issues:
- Check logs: `mvn spring-boot:run` output
- Verify database connection
- Check application.properties
- Review Hibernate dialect setting

---

**Status**: ✅ **Database Migration Complete**

Your application is now using PostgreSQL instead of H2! 🎉

---

**Version**: 1.0.0  
**Date**: January 12, 2026  
**Database**: PostgreSQL (Local)

