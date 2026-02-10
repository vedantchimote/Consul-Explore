# Prerequisites

Before you begin, ensure your system meets these requirements.

## System Requirements

### Hardware

| Resource | Minimum | Recommended |
|----------|---------|-------------|
| **RAM** | 8 GB | 16 GB |
| **CPU** | 2 cores | 4+ cores |
| **Disk Space** | 10 GB free | 20 GB free |
| **Network** | Internet connection | Stable broadband |

> [!WARNING]
> Running with less than 8GB RAM may cause services to crash or perform poorly.

### Operating Systems

Supported platforms:

- ✅ **Windows 10/11** (with WSL2 for Docker)
- ✅ **macOS** 10.15+ (Catalina or later)
- ✅ **Linux** (Ubuntu 20.04+, Debian 10+, CentOS 8+, Fedora 33+)

## Required Software

### 1. Docker Desktop

**Version**: 4.0.0 or later

<!-- tabs:start -->

#### **Windows**

1. Download from [Docker Desktop for Windows](https://www.docker.com/products/docker-desktop)
2. Run the installer
3. Enable WSL2 backend during installation
4. Restart your computer

**Verify installation:**
```cmd
docker --version
docker-compose --version
```

**Configure resources:**
1. Open Docker Desktop
2. Go to Settings → Resources
3. Set Memory to at least 8GB
4. Set CPUs to at least 2
5. Click "Apply & Restart"

#### **macOS**

1. Download from [Docker Desktop for Mac](https://www.docker.com/products/docker-desktop)
2. Drag Docker.app to Applications
3. Launch Docker from Applications
4. Follow the setup wizard

**Verify installation:**
```bash
docker --version
docker-compose --version
```

**Configure resources:**
1. Click Docker icon in menu bar
2. Select Preferences → Resources
3. Set Memory to at least 8GB
4. Set CPUs to at least 2
5. Click "Apply & Restart"

#### **Linux**

**Install Docker Engine:**
```bash
# Ubuntu/Debian
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh
sudo usermod -aG docker $USER

# Log out and back in for group changes to take effect
```

**Install Docker Compose:**
```bash
sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
```

**Verify installation:**
```bash
docker --version
docker-compose --version
```

<!-- tabs:end -->

### 2. Git (Optional)

**Version**: 2.0 or later

Only needed if cloning from repository.

<!-- tabs:start -->

#### **Windows**

Download from [Git for Windows](https://git-scm.com/download/win)

#### **macOS**

```bash
# Using Homebrew
brew install git

# Or download from
# https://git-scm.com/download/mac
```

#### **Linux**

```bash
# Ubuntu/Debian
sudo apt-get install git

# CentOS/RHEL
sudo yum install git

# Fedora
sudo dnf install git
```

<!-- tabs:end -->

**Verify:**
```bash
git --version
```

## Optional Tools

### For Local Development

If you want to build/modify services locally:

#### Java Development Kit (JDK)

**Version**: 17 or later

<!-- tabs:start -->

#### **Windows**

Download from [Adoptium](https://adoptium.net/)

#### **macOS**

```bash
brew install openjdk@17
```

#### **Linux**

```bash
# Ubuntu/Debian
sudo apt-get install openjdk-17-jdk

# CentOS/RHEL
sudo yum install java-17-openjdk-devel
```

<!-- tabs:end -->

**Verify:**
```bash
java -version
```

#### Apache Maven

**Version**: 3.9 or later

<!-- tabs:start -->

#### **Windows**

Download from [Maven Downloads](https://maven.apache.org/download.cgi)

#### **macOS**

```bash
brew install maven
```

#### **Linux**

```bash
# Ubuntu/Debian
sudo apt-get install maven

# CentOS/RHEL
sudo yum install maven
```

<!-- tabs:end -->

**Verify:**
```bash
mvn -version
```

### For Testing

#### cURL

Most systems have cURL pre-installed.

**Verify:**
```bash
curl --version
```

If not installed:

<!-- tabs:start -->

#### **Windows**

Included in Windows 10+ by default.

#### **macOS**

Pre-installed.

#### **Linux**

```bash
sudo apt-get install curl  # Ubuntu/Debian
sudo yum install curl      # CentOS/RHEL
```

<!-- tabs:end -->

#### jq (JSON processor)

Optional but useful for parsing JSON responses.

<!-- tabs:start -->

#### **Windows**

```cmd
# Using Chocolatey
choco install jq

# Or download from
# https://stedolan.github.io/jq/download/
```

#### **macOS**

```bash
brew install jq
```

#### **Linux**

```bash
sudo apt-get install jq  # Ubuntu/Debian
sudo yum install jq      # CentOS/RHEL
```

<!-- tabs:end -->

## Port Requirements

Ensure these ports are available:

| Port | Service | Protocol |
|------|---------|----------|
| 8080 | API Gateway | HTTP |
| 8500 | Consul UI/API | HTTP |
| 8502 | Consul gRPC | gRPC |
| 8600 | Consul DNS | UDP |
| 9090 | Prometheus | HTTP |
| 16686 | Jaeger UI | HTTP |
| 3000 | Grafana | HTTP |
| 9102-9106 | Envoy Metrics | HTTP |

### Check Port Availability

<!-- tabs:start -->

#### **Windows**

```cmd
netstat -an | findstr "8080 8500 9090 16686 3000"
```

#### **Linux/Mac**

```bash
lsof -i :8080,8500,9090,16686,3000
```

<!-- tabs:end -->

If ports are in use, you can either:
1. Stop the conflicting service
2. Modify `docker-compose.yml` to use different ports

## Network Requirements

### Internet Access

Required for:
- Downloading Docker images
- Maven dependencies (if building locally)
- Accessing external documentation

### Firewall Configuration

Ensure Docker can:
- Pull images from Docker Hub
- Create bridge networks
- Bind to localhost ports

## Verification Checklist

Before proceeding, verify:

- [ ] Docker Desktop installed and running
- [ ] Docker has 8GB+ RAM allocated
- [ ] Docker Compose is available
- [ ] Required ports are free
- [ ] Internet connection is stable
- [ ] At least 10GB disk space available

### Run Verification Script

<!-- tabs:start -->

#### **Windows**

```cmd
docker info
docker-compose --version
```

#### **Linux/Mac**

```bash
#!/bin/bash
echo "Checking prerequisites..."

# Check Docker
if command -v docker &> /dev/null; then
    echo "✓ Docker installed: $(docker --version)"
else
    echo "✗ Docker not found"
fi

# Check Docker Compose
if command -v docker-compose &> /dev/null; then
    echo "✓ Docker Compose installed: $(docker-compose --version)"
else
    echo "✗ Docker Compose not found"
fi

# Check Docker is running
if docker info &> /dev/null; then
    echo "✓ Docker is running"
else
    echo "✗ Docker is not running"
fi

# Check available memory
total_mem=$(free -g | awk 'NR==2 {print $2}')
echo "✓ Total memory: ${total_mem}GB"

# Check disk space
available_space=$(df -BG . | awk 'NR==2 {print $4}' | sed 's/G//')
echo "✓ Available disk space: ${available_space}GB"
```

<!-- tabs:end -->

## Troubleshooting Prerequisites

### Docker Not Starting

**Windows:**
1. Ensure Hyper-V is enabled
2. Enable WSL2
3. Restart Docker Desktop
4. Check Windows Event Viewer for errors

**macOS:**
1. Check System Preferences → Security & Privacy
2. Allow Docker in Firewall settings
3. Restart Docker Desktop

**Linux:**
1. Check Docker service status: `sudo systemctl status docker`
2. Start Docker: `sudo systemctl start docker`
3. Enable on boot: `sudo systemctl enable docker`

### Insufficient Resources

**Increase Docker resources:**
1. Open Docker Desktop settings
2. Go to Resources
3. Increase Memory and CPU allocation
4. Apply and restart

### Port Conflicts

**Find process using port:**

<!-- tabs:start -->

#### **Windows**

```cmd
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

#### **Linux/Mac**

```bash
lsof -ti:8080
kill -9 <PID>
```

<!-- tabs:end -->

## Next Steps

Once all prerequisites are met:

1. **[Quick Start](quickstart.md)** - Get the system running
2. **[Installation](installation.md)** - Detailed installation guide
3. **[First Steps](first-steps.md)** - Make your first API calls

---

> [!TIP]
> Having issues? Check the [Troubleshooting Guide](troubleshooting.md) or open an issue on GitHub.
