# Deployment Guide

## Building the JAR

### Quick Build
```bash
# Build JAR with tests
./build-jar.sh

# Or build manually
./gradlew clean bootJar
```

The JAR will be created in `build/libs/grails-crud-api-0.1.jar`

## Deployment Requirements

### Target Environment Requirements
- **Java 8 or higher**
- **Minimum 512MB RAM**
- **50MB disk space**
- **Network access** (if external database used)

### Check Java Version
```bash
java -version
```

## Deployment Methods

### Method 1: Simple JAR Deployment

1. **Copy JAR to target server:**
   ```bash
   scp build/libs/grails-crud-api-0.1.jar user@server:/opt/grails-crud-api/
   ```

2. **Run the application:**
   ```bash
   cd /opt/grails-crud-api
   java -jar grails-crud-api-0.1.jar
   ```

### Method 2: Production Deployment

1. **Copy JAR and create directory structure:**
   ```bash
   # On target server
   sudo mkdir -p /opt/grails-crud-api/{data,logs}
   sudo chown $USER:$USER /opt/grails-crud-api -R
   
   # Copy JAR
   scp build/libs/grails-crud-api-0.1.jar user@server:/opt/grails-crud-api/
   ```

2. **Run with production profile:**
   ```bash
   cd /opt/grails-crud-api
   java -jar grails-crud-api-0.1.jar --spring.profiles.active=prod
   ```

### Method 3: Background Service

1. **Create systemd service file:**
   ```bash
   sudo nano /etc/systemd/system/grails-crud-api.service
   ```

2. **Service configuration:**
   ```ini
   [Unit]
   Description=Grails CRUD API
   After=network.target
   
   [Service]
   Type=simple
   User=appuser
   WorkingDirectory=/opt/grails-crud-api
   ExecStart=/usr/bin/java -jar /opt/grails-crud-api/grails-crud-api-0.1.jar --spring.profiles.active=prod
   Restart=always
   RestartSec=10
   
   [Install]
   WantedBy=multi-user.target
   ```

3. **Start service:**
   ```bash
   sudo systemctl daemon-reload
   sudo systemctl enable grails-crud-api
   sudo systemctl start grails-crud-api
   sudo systemctl status grails-crud-api
   ```

## Configuration Options

### Environment Variables
```bash
# Set custom port
export SERVER_PORT=9090

# Set custom database location
export SPRING_DATASOURCE_URL=jdbc:h2:file:/data/mydb

# Set log level
export LOGGING_LEVEL_COM_EXAMPLE=DEBUG
```

### Command Line Arguments
```bash
# Custom port
java -jar grails-crud-api-0.1.jar --server.port=9090

# Production profile
java -jar grails-crud-api-0.1.jar --spring.profiles.active=prod

# Custom database
java -jar grails-crud-api-0.1.jar --spring.datasource.url=jdbc:h2:file:/data/mydb

# Multiple options
java -jar grails-crud-api-0.1.jar \
  --spring.profiles.active=prod \
  --server.port=9090 \
  --logging.level.com.example=INFO
```

## Health Checks

### Application Health
```bash
# Check if application is running
curl http://localhost:8080/actuator/health

# Check API endpoints
curl http://localhost:8080/api/products
```

### Service Status
```bash
# Check systemd service
sudo systemctl status grails-crud-api

# View logs
sudo journalctl -u grails-crud-api -f

# View application logs
tail -f /opt/grails-crud-api/logs/grails-crud-api.log
```

## Database

### H2 Database Files
- **Development**: In-memory (lost on restart)
- **Production**: File-based in `./data/proddb.*`

### Database Console (Development Only)
```bash
# Access H2 console
http://localhost:8080/dbconsole
```

## Troubleshooting

### Common Issues

1. **Port already in use:**
   ```bash
   # Find process using port
   lsof -i :8080
   
   # Kill process
   kill -9 <PID>
   
   # Or use different port
   java -jar app.jar --server.port=9090
   ```

2. **Java not found:**
   ```bash
   # Install Java
   sudo apt update
   sudo apt install openjdk-8-jre
   
   # Or specify Java path
   /usr/lib/jvm/java-8-openjdk/bin/java -jar app.jar
   ```

3. **Permission denied:**
   ```bash
   # Make JAR executable
   chmod +x grails-crud-api-0.1.jar
   
   # Check directory permissions
   ls -la /opt/grails-crud-api/
   ```

4. **Out of memory:**
   ```bash
   # Increase heap size
   java -Xmx1024m -jar grails-crud-api-0.1.jar
   ```

## Monitoring

### Log Files
- **Application logs**: `/opt/grails-crud-api/logs/grails-crud-api.log`
- **System logs**: `sudo journalctl -u grails-crud-api`

### Metrics
- **Health endpoint**: `http://localhost:8080/actuator/health`
- **Info endpoint**: `http://localhost:8080/actuator/info`

## Backup

### Database Backup
```bash
# Copy H2 database files
cp /opt/grails-crud-api/data/proddb.* /backup/location/
```

### Application Backup
```bash
# Backup entire application directory
tar -czf grails-crud-api-backup-$(date +%Y%m%d).tar.gz /opt/grails-crud-api/
```

## Updates

### Deploy New Version
```bash
# Stop service
sudo systemctl stop grails-crud-api

# Backup current version
cp grails-crud-api-0.1.jar grails-crud-api-0.1.jar.backup

# Copy new JAR
scp build/libs/grails-crud-api-0.2.jar user@server:/opt/grails-crud-api/

# Update symlink or rename
mv grails-crud-api-0.2.jar grails-crud-api-0.1.jar

# Start service
sudo systemctl start grails-crud-api
```
