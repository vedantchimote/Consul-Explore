# Docsify Documentation

This directory contains the comprehensive Docsify documentation for the Consul Connect Service Mesh project.

## What is Docsify?

Docsify is a magical documentation site generator that:
- Generates documentation website on-the-fly
- No static HTML files needed
- Beautiful and responsive design
- Full-text search
- Multiple themes
- Plugin ecosystem

## Viewing the Documentation

### Option 1: Using Python (Simplest)

If you have Python installed:

```bash
# Navigate to docs directory
cd docs

# Start a simple HTTP server
python -m http.server 3000

# Open browser to http://localhost:3000
```

### Option 2: Using Node.js

If you have Node.js installed:

```bash
# Install docsify-cli globally
npm install -g docsify-cli

# Navigate to docs directory
cd docs

# Serve the documentation
docsify serve

# Open browser to http://localhost:3000
```

### Option 3: Using Docker

```bash
# From project root
docker run -it -p 3000:3000 -v $(pwd)/docs:/docs node:alpine sh -c "npm install -g docsify-cli && docsify serve /docs"

# Open browser to http://localhost:3000
```

### Option 4: Live Server (VS Code)

If you use VS Code:

1. Install "Live Server" extension
2. Right-click on `docs/index.html`
3. Select "Open with Live Server"

## Documentation Structure

```
docs/
├── index.html              # Docsify configuration
├── README.md              # Home page
├── _coverpage.md          # Cover page
├── _sidebar.md            # Sidebar navigation
├── _navbar.md             # Top navigation
│
├── quickstart.md          # Quick start guide
├── prerequisites.md       # Prerequisites
├── installation.md        # Installation guide
├── first-steps.md         # First steps tutorial
│
├── architecture.md        # Architecture overview
├── architecture-design.md # System design details
├── architecture-communication.md  # Communication patterns
├── architecture-security.md       # Security model
├── architecture-network.md        # Network topology
│
├── services-*.md          # Service documentation
├── features-*.md          # Feature documentation
├── traffic-*.md           # Traffic management
├── observability-*.md     # Observability guides
├── config-*.md            # Configuration guides
├── monitoring-*.md        # Monitoring guides
├── scenario-*.md          # Practical scenarios
├── operations-*.md        # Operations guides
│
├── best-practices.md      # Best practices
├── troubleshooting.md     # Troubleshooting guide
├── glossary.md            # Terminology glossary
├── faq.md                 # FAQ
└── changelog.md           # Version history
```

## Features

### Search

Full-text search across all documentation:
- Click search icon (top right)
- Type your query
- Results appear instantly

### Mermaid Diagrams

Interactive diagrams using Mermaid:
- Architecture diagrams
- Sequence diagrams
- State diagrams
- Flowcharts

### Code Highlighting

Syntax highlighting for:
- Bash/Shell
- Java
- JSON
- YAML
- Docker
- Properties files

### Tabs

Content organized in tabs:
- Platform-specific instructions
- Multiple examples
- Alternative approaches

### Alerts

Styled alert boxes:
- Notes (blue)
- Tips (green)
- Warnings (yellow)
- Important (red)

### Pagination

Navigate between pages:
- Previous/Next buttons
- Cross-chapter navigation
- Breadcrumb trail

## Customization

### Themes

Edit `index.html` to change theme:

```html
<!-- Current theme -->
<link rel="stylesheet" href="//cdn.jsdelivr.net/npm/docsify@4/lib/themes/vue.css">

<!-- Alternative themes -->
<link rel="stylesheet" href="//cdn.jsdelivr.net/npm/docsify@4/lib/themes/buble.css">
<link rel="stylesheet" href="//cdn.jsdelivr.net/npm/docsify@4/lib/themes/dark.css">
<link rel="stylesheet" href="//cdn.jsdelivr.net/npm/docsify@4/lib/themes/pure.css">
```

### Colors

Edit CSS variables in `index.html`:

```css
:root {
  --theme-color: #42b983;  /* Primary color */
  --theme-color-dark: #2c8c5f;  /* Dark variant */
}
```

### Plugins

Add plugins in `index.html`:

```html
<!-- Example: Add emoji support -->
<script src="//cdn.jsdelivr.net/npm/docsify/lib/plugins/emoji.min.js"></script>

<!-- Example: Add zoom image -->
<script src="//cdn.jsdelivr.net/npm/docsify/lib/plugins/zoom-image.min.js"></script>
```

## Adding New Pages

1. Create a new `.md` file in `docs/`
2. Add content using Markdown
3. Add link to `_sidebar.md`
4. (Optional) Add to `_navbar.md`

Example:

```markdown
<!-- docs/my-new-page.md -->
# My New Page

Content goes here...
```

```markdown
<!-- docs/_sidebar.md -->
* [Home](/)
* [My New Page](my-new-page.md)
```

## Markdown Features

### Basic Formatting

```markdown
# Heading 1
## Heading 2
### Heading 3

**Bold text**
*Italic text*
`Code`

- Bullet list
1. Numbered list

[Link text](url)
![Image alt](image-url)
```

### Alerts

```markdown
> [!NOTE]
> This is a note

> [!TIP]
> This is a tip

> [!WARNING]
> This is a warning

> [!DANGER]
> This is important
```

### Tabs

```markdown
<!-- tabs:start -->

#### **Tab 1**

Content for tab 1

#### **Tab 2**

Content for tab 2

<!-- tabs:end -->
```

### Mermaid Diagrams

````markdown
```mermaid
graph LR
    A[Start] --> B[Process]
    B --> C[End]
```
````

### Code Blocks

````markdown
```bash
# Bash code
echo "Hello World"
```

```java
// Java code
public class Hello {
    public static void main(String[] args) {
        System.out.println("Hello World");
    }
}
```
````

## Publishing

### GitHub Pages

1. Push docs to GitHub
2. Go to repository Settings
3. Enable GitHub Pages
4. Select source: `main` branch, `/docs` folder
5. Access at `https://username.github.io/repo-name/`

### Netlify

1. Connect repository to Netlify
2. Set build command: (none)
3. Set publish directory: `docs`
4. Deploy!

### Vercel

1. Import repository to Vercel
2. Set framework preset: Other
3. Set output directory: `docs`
4. Deploy!

## Troubleshooting

### Styles not loading

Check that `index.html` is being served correctly:
- Use a proper HTTP server (not `file://`)
- Check browser console for errors
- Verify CDN links are accessible

### Search not working

Ensure:
- Search plugin is loaded in `index.html`
- JavaScript is enabled in browser
- Content is properly formatted Markdown

### Mermaid diagrams not rendering

Check:
- Mermaid plugin is loaded
- Diagram syntax is correct
- Browser supports ES6 modules

### Links broken

Ensure:
- File paths are relative to `docs/`
- File extensions are included (`.md`)
- Files exist at specified paths

## Resources

- [Docsify Documentation](https://docsify.js.org/)
- [Markdown Guide](https://www.markdownguide.org/)
- [Mermaid Documentation](https://mermaid-js.github.io/)
- [Docsify Plugins](https://docsify.js.org/#/plugins)

## Support

For issues with:
- **Documentation content**: Open issue in project repository
- **Docsify itself**: See [Docsify GitHub](https://github.com/docsifyjs/docsify)
- **Mermaid diagrams**: See [Mermaid GitHub](https://github.com/mermaid-js/mermaid)

---

Enjoy the documentation! 📚
