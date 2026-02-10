# Documentation Guide

Complete guide to the Consul Connect Service Mesh documentation.

## 📚 Documentation Overview

This project includes comprehensive documentation in two formats:

1. **Markdown Files** - Static documentation in the root and `docs/` directory
2. **Docsify Site** - Interactive documentation website with search, diagrams, and navigation

## 🚀 Quick Access

### View Documentation Website

**Option 1: Python (Simplest)**
```bash
# Windows
serve-docs.bat

# Linux/Mac
chmod +x serve-docs.sh
./serve-docs.sh
```

Then open: http://localhost:3000

**Option 2: Node.js**
```bash
npm install -g docsify-cli
cd docs
docsify serve
```

**Option 3: Docker**
```bash
docker run -it -p 3000:3000 -v $(pwd)/docs:/docs node:alpine sh -c "npm install -g docsify-cli && docsify serve /docs"
```

### Read Markdown Files

All documentation is also available as standalone Markdown files:

- **[README.md](README.md)** - Main project documentation
- **[QUICKSTART.md](QUICKSTART.md)** - 5-minute quick start
- **[docs/](docs/)** - Complete documentation site

## 📖 Documentation Structure

### Getting Started

| Document | Description | Location |
|----------|-------------|----------|
| **Quick Start** | Get running in 5 minutes | [docs/quickstart.md](docs/quickstart.md) |
| **Prerequisites** | System requirements and setup | [docs/prerequisites.md](docs/prerequisites.md) |
| **Installation** | Detailed installation guide | [docs/installation.md](docs/installation.md) |
| **First Steps** | Your first API calls | [docs/first-steps.md](docs/first-steps.md) |

### Architecture

| Document | Description | Location |
|----------|-------------|----------|
| **Architecture Overview** | System design and components | [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) |
| **System Design** | Design principles and patterns | [docs/architecture-design.md](docs/architecture-design.md) |
| **Communication** | Service communication patterns | [docs/architecture-communication.md](docs/architecture-communication.md) |
| **Security Model** | Security architecture | [docs/architecture-security.md](docs/architecture-security.md) |
| **Network Topology** | Network design | [docs/architecture-network.md](docs/architecture-network.md) |

### Configuration

| Document | Description | Location |
|----------|-------------|----------|
| **Configuration Guide** | All configuration examples | [docs/CONFIGURATION.md](docs/CONFIGURATION.md) |
| **Service Registration** | How to register services | [docs/config-registration.md](docs/config-registration.md) |
| **Service Intentions** | Security policies | [docs/config-intentions.md](docs/config-intentions.md) |
| **Traffic Rules** | Traffic management config | [docs/config-traffic.md](docs/config-traffic.md) |
| **Health Checks** | Health check configuration | [docs/config-health.md](docs/config-health.md) |

### Practical Guides

| Document | Description | Location |
|----------|-------------|----------|
| **Scenarios** | Step-by-step tutorials | [docs/SCENARIOS.md](docs/SCENARIOS.md) |
| **Canary Deployment** | Gradual rollout guide | [docs/scenario-canary.md](docs/scenario-canary.md) |
| **Circuit Breaker** | Failover testing | [docs/scenario-circuit-breaker.md](docs/scenario-circuit-breaker.md) |
| **Zero-Trust Security** | Security implementation | [docs/scenario-zero-trust.md](docs/scenario-zero-trust.md) |
| **Request Routing** | Traffic routing guide | [docs/scenario-routing.md](docs/scenario-routing.md) |
| **End-to-End Tracing** | Distributed tracing guide | [docs/scenario-tracing.md](docs/scenario-tracing.md) |

### Monitoring & Operations

| Document | Description | Location |
|----------|-------------|----------|
| **Monitoring Guide** | Complete monitoring setup | [docs/MONITORING.md](docs/MONITORING.md) |
| **Alert Rules** | Prometheus alerts | [docs/monitoring-alerts.md](docs/monitoring-alerts.md) |
| **Deployment** | Production deployment | [docs/operations-deployment.md](docs/operations-deployment.md) |
| **Troubleshooting** | Common issues and solutions | [docs/troubleshooting.md](docs/troubleshooting.md) |

### Reference

| Document | Description | Location |
|----------|-------------|----------|
| **Glossary** | Service mesh terminology | [docs/glossary.md](docs/glossary.md) |
| **FAQ** | Frequently asked questions | [docs/faq.md](docs/faq.md) |
| **Best Practices** | Production-ready patterns | [docs/best-practices.md](docs/best-practices.md) |
| **Changelog** | Version history | [docs/changelog.md](docs/changelog.md) |

## 🎨 Documentation Features

### Interactive Website

The Docsify documentation site includes:

✅ **Full-Text Search** - Search across all documentation
✅ **Mermaid Diagrams** - Interactive architecture diagrams
✅ **Code Highlighting** - Syntax highlighting for multiple languages
✅ **Tabbed Content** - Platform-specific instructions
✅ **Alert Boxes** - Notes, tips, warnings, and important callouts
✅ **Pagination** - Easy navigation between pages
✅ **Responsive Design** - Works on desktop, tablet, and mobile
✅ **Dark Mode** - (Can be enabled in settings)

### Diagram Examples

The documentation includes various Mermaid diagrams:

- **Architecture Diagrams** - System overview
- **Sequence Diagrams** - Request flows
- **State Diagrams** - Service states
- **Flowcharts** - Decision trees
- **Gantt Charts** - Trace timelines

### Code Examples

Code examples for:
- Bash/Shell scripts
- Java code
- JSON configurations
- YAML files
- Docker commands
- cURL commands

## 📝 Documentation Sections

### 1. Getting Started (Beginners)

Start here if you're new to the project:

1. Read [Quick Start](docs/quickstart.md)
2. Check [Prerequisites](docs/prerequisites.md)
3. Follow [Installation](docs/installation.md)
4. Try [First Steps](docs/first-steps.md)

**Time**: 30 minutes

### 2. Understanding Architecture (Intermediate)

Learn how the system works:

1. Read [Architecture Overview](docs/ARCHITECTURE.md)
2. Study [System Design](docs/architecture-design.md)
3. Understand [Communication Patterns](docs/architecture-communication.md)
4. Review [Security Model](docs/architecture-security.md)

**Time**: 1-2 hours

### 3. Hands-On Practice (Intermediate)

Try practical scenarios:

1. [Canary Deployment](docs/scenario-canary.md)
2. [Circuit Breaker Testing](docs/scenario-circuit-breaker.md)
3. [Zero-Trust Security](docs/scenario-zero-trust.md)
4. [Request Routing](docs/scenario-routing.md)
5. [End-to-End Tracing](docs/scenario-tracing.md)

**Time**: 2-3 hours

### 4. Configuration Deep Dive (Advanced)

Master configuration:

1. [Service Registration](docs/config-registration.md)
2. [Service Intentions](docs/config-intentions.md)
3. [Traffic Management](docs/config-traffic.md)
4. [Health Checks](docs/config-health.md)

**Time**: 1-2 hours

### 5. Operations & Monitoring (Advanced)

Production operations:

1. [Monitoring Setup](docs/MONITORING.md)
2. [Alert Configuration](docs/monitoring-alerts.md)
3. [Deployment Guide](docs/operations-deployment.md)
4. [Troubleshooting](docs/troubleshooting.md)

**Time**: 2-3 hours

## 🎯 Learning Paths

### Path 1: Quick Demo (30 minutes)

Perfect for showcasing the project:

1. [Quick Start](docs/quickstart.md) - Get it running
2. Test the API
3. View Consul UI
4. Check Grafana dashboards

### Path 2: Portfolio Project (4-6 hours)

Understand enough to discuss in interviews:

1. Quick Start
2. [Architecture Overview](docs/ARCHITECTURE.md)
3. [Practical Scenarios](docs/SCENARIOS.md)
4. [Best Practices](docs/best-practices.md)

### Path 3: Deep Learning (2-3 days)

Master service mesh concepts:

1. All Getting Started docs
2. All Architecture docs
3. All Practical Scenarios
4. All Configuration guides
5. Operations & Monitoring

### Path 4: Production Implementation (1 week)

Prepare for production use:

1. Complete Deep Learning path
2. Study [Best Practices](docs/best-practices.md)
3. Review [Operations Guide](docs/operations-deployment.md)
4. Set up [Monitoring](docs/MONITORING.md)
5. Practice [Troubleshooting](docs/troubleshooting.md)

## 🔍 Finding Information

### Use the Search

The Docsify site has full-text search:
1. Click search icon (top right)
2. Type your query
3. Results appear instantly

### Browse by Topic

Use the sidebar navigation to browse:
- Organized by topic
- Hierarchical structure
- Easy to scan

### Check the FAQ

Common questions answered in [FAQ](docs/faq.md):
- Setup issues
- Usage questions
- Troubleshooting
- Learning resources

### Use the Glossary

Unfamiliar terms? Check [Glossary](docs/glossary.md):
- Service mesh terminology
- Consul Connect concepts
- Acronyms and abbreviations

## 📱 Accessing Documentation

### Online (Recommended)

Serve the documentation locally:
```bash
./serve-docs.sh  # or serve-docs.bat on Windows
```

Access at: http://localhost:3000

### Offline

All documentation is available as Markdown files:
- Read directly in GitHub
- View in any Markdown editor
- Convert to PDF if needed

### Mobile

The Docsify site is responsive:
- Works on phones and tablets
- Touch-friendly navigation
- Readable on small screens

## 🛠️ Customizing Documentation

### Change Theme

Edit `docs/index.html`:
```html
<link rel="stylesheet" href="//cdn.jsdelivr.net/npm/docsify@4/lib/themes/vue.css">
```

Available themes:
- vue (current)
- buble
- dark
- pure

### Add Pages

1. Create `.md` file in `docs/`
2. Add to `docs/_sidebar.md`
3. Write content in Markdown

### Modify Navigation

Edit these files:
- `docs/_sidebar.md` - Left sidebar
- `docs/_navbar.md` - Top navigation
- `docs/_coverpage.md` - Cover page

## 📤 Publishing Documentation

### GitHub Pages

1. Push to GitHub
2. Enable GitHub Pages in Settings
3. Select source: `main` branch, `/docs` folder
4. Access at `https://username.github.io/repo/`

### Netlify

1. Connect repository
2. Set publish directory: `docs`
3. Deploy automatically

### Vercel

1. Import repository
2. Set output directory: `docs`
3. Deploy with one click

## 🤝 Contributing to Documentation

Improvements welcome!

### Fixing Typos

1. Edit the `.md` file
2. Submit a pull request

### Adding Content

1. Create new `.md` file
2. Add to sidebar
3. Follow existing format
4. Submit pull request

### Improving Diagrams

1. Edit Mermaid code
2. Test rendering
3. Submit pull request

## 📞 Getting Help

### Documentation Issues

- Typos or errors: Open an issue
- Missing content: Request in issue
- Unclear sections: Ask for clarification

### Technical Issues

- Check [Troubleshooting](docs/troubleshooting.md)
- Review [FAQ](docs/faq.md)
- Open GitHub issue

## 📊 Documentation Statistics

- **Total Pages**: 40+
- **Code Examples**: 200+
- **Diagrams**: 50+
- **Screenshots**: (To be added)
- **Words**: 50,000+

## ✅ Documentation Checklist

Before using the project, ensure you've read:

- [ ] [Quick Start](docs/quickstart.md)
- [ ] [Prerequisites](docs/prerequisites.md)
- [ ] [Architecture Overview](docs/ARCHITECTURE.md)
- [ ] At least one [Practical Scenario](docs/SCENARIOS.md)

For production use, also read:
- [ ] [Best Practices](docs/best-practices.md)
- [ ] [Monitoring Guide](docs/MONITORING.md)
- [ ] [Operations Guide](docs/operations-deployment.md)
- [ ] [Troubleshooting](docs/troubleshooting.md)

---

**Happy Learning!** 📚

For questions or feedback, open an issue on GitHub.
