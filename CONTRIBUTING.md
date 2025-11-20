# Contributing to DroidRtsp

Thank you for your interest in contributing to DroidRtsp! This document provides guidelines and information for contributors.

## Code of Conduct

Be respectful and inclusive. We welcome contributions from everyone.

## How to Contribute

### Reporting Bugs

1. Check if the issue already exists in GitHub Issues
2. If not, create a new issue with:
   - Clear, descriptive title
   - Steps to reproduce
   - Expected vs actual behavior
   - Android version and device model
   - App version
   - Relevant logs from Logcat

### Suggesting Features

1. Check existing issues and TODO.md
2. Create a new issue describing:
   - The problem you're trying to solve
   - Your proposed solution
   - Any alternatives considered
   - Mockups or examples if applicable

### Code Contributions

#### Getting Started

1. Fork the repository
2. Clone your fork:
   ```bash
   git clone https://github.com/YOUR_USERNAME/droidRtsp.git
   ```
3. Create a feature branch:
   ```bash
   git checkout -b feature/your-feature-name
   ```

#### Development Guidelines

**Code Style:**
- Follow Kotlin coding conventions
- Use meaningful variable and function names
- Add comments for complex logic
- Keep functions focused and small

**Architecture:**
- Maintain separation of concerns
- Follow the existing architecture pattern
- Don't mix UI and business logic
- Use appropriate threading

**Testing:**
- Add unit tests for new functionality
- Test on multiple Android versions
- Test on different screen sizes
- Test with limited resources (low memory, slow network)

**Documentation:**
- Update README if you change functionality
- Add KDoc comments for public APIs
- Update IMPLEMENTATION.md for architectural changes
- Update TODO.md to mark completed items

#### Making Changes

1. Make your changes in your feature branch
2. Test thoroughly:
   ```bash
   ./gradlew test
   ./gradlew lint
   ```
3. Commit with clear messages:
   ```bash
   git commit -m "Add feature: describe what you added"
   ```
4. Push to your fork:
   ```bash
   git push origin feature/your-feature-name
   ```

#### Submitting Pull Request

1. Ensure your code builds without errors
2. Update documentation as needed
3. Create a Pull Request with:
   - Clear title describing the change
   - Description of what changed and why
   - Reference to related issues
   - Screenshots for UI changes
   - Test results

### Pull Request Review Process

1. Maintainers will review your PR
2. Address any feedback or requested changes
3. Once approved, your PR will be merged

## Development Setup

### Prerequisites
- Android Studio (latest stable version)
- Android SDK (API 23+)
- Git
- Java 8+

### Building

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Run tests
./gradlew test

# Run lint
./gradlew lint
```

### Project Structure

```
droidRtsp/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/wjdavis5/droidrtsp/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── RtspService.kt
│   │   │   │   └── RtspServer.kt
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   └── test/
│   └── build.gradle
├── docs/
├── README.md
├── LICENSE
└── CONTRIBUTING.md
```

## Areas for Contribution

Check TODO.md for a comprehensive list of planned features. Here are some good starting points:

### Good First Issues
- Improve error messages
- Add input validation
- UI improvements
- Documentation updates
- Code cleanup and refactoring

### Intermediate
- H.264 encoder integration
- RTP packet implementation
- Audio streaming
- Statistics display

### Advanced
- RTCP support
- Authentication
- Encryption
- WebRTC support

## Commit Message Guidelines

Use clear, descriptive commit messages:

```
Add feature: short description

Longer description if needed explaining what changed and why.
Include references to issues: Fixes #123
```

**Types:**
- `Add:` New feature
- `Fix:` Bug fix
- `Update:` Changes to existing feature
- `Refactor:` Code restructuring
- `Docs:` Documentation changes
- `Test:` Test additions or changes
- `Style:` Code style changes (formatting, etc.)

## Code Review Guidelines

When reviewing PRs:
- Be constructive and respectful
- Focus on the code, not the person
- Suggest improvements, don't demand
- Explain your reasoning
- Approve when ready, request changes when needed

## Testing Guidelines

### Manual Testing Checklist
- [ ] App builds without errors
- [ ] App installs successfully
- [ ] Permissions are requested and handled correctly
- [ ] Camera preview works
- [ ] Server starts and stops correctly
- [ ] Client can connect and stream
- [ ] App works in background
- [ ] Notification shows correctly
- [ ] Configuration changes work
- [ ] App doesn't crash on edge cases

### Test on Multiple Devices
- Test on at least one older device (API 23-24)
- Test on current Android version
- Test on different screen sizes
- Test with different camera configurations

## Documentation

Good documentation is crucial:
- Keep README.md up to date
- Update IMPLEMENTATION.md for architectural changes
- Add code comments for complex logic
- Update QUICKSTART.md for setup changes
- Mark completed items in TODO.md

## Questions?

If you have questions:
1. Check existing documentation
2. Search closed issues
3. Ask in GitHub Discussions
4. Create a new issue with the "question" label

## License

By contributing, you agree that your contributions will be licensed under the MIT License.

Thank you for contributing to DroidRtsp! 🎉
