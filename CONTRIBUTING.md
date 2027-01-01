# 🤝 Contributing Guide

Thank you for your interest in contributing to the Placement Management System! This guide helps you get started.

---

## Table of Contents

1. [Code of Conduct](#code-of-conduct)
2. [How to Contribute](#how-to-contribute)
3. [Development Setup](#development-setup)
4. [Coding Standards](#coding-standards)
5. [Git Workflow](#git-workflow)
6. [Testing](#testing)
7. [Pull Request Process](#pull-request-process)
8. [Code Review](#code-review)
9. [Commit Messages](#commit-messages)
10. [Documentation](#documentation)

---

## Code of Conduct

### Our Commitment

We are committed to providing a welcoming and inspiring community for all contributors.

### Expected Behavior

- Use welcoming and inclusive language
- Be respectful of differing opinions
- Accept constructive criticism gracefully
- Focus on what is best for the community
- Show empathy towards other community members

### Unacceptable Behavior

- Harassing or discriminatory language
- Personal attacks or insults
- Any form of trolling or manipulation
- Public or private harassment
- Sharing private information without consent

---

## How to Contribute

### Report Bugs

1. Check existing issues first
2. Create a new issue with:
   - Clear, descriptive title
   - Steps to reproduce
   - Expected behavior
   - Actual behavior
   - Screenshots if applicable
   - Your environment (OS, browser, versions)

### Suggest Features

1. Check if feature already exists
2. Create an issue with label `enhancement`
3. Provide clear use case and examples
4. Explain why this feature is needed

### Improve Documentation

1. Fork the repository
2. Update relevant documentation files
3. Create a pull request with changes
4. Reference issue if applicable

### Submit Code Changes

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Write/update tests
5. Ensure all tests pass
6. Create a pull request

---

## Development Setup

### Prerequisites

- Git
- Node.js 18+ and npm
- Java 17 JDK
- Maven 3.6+
- MySQL 8.0+
- Visual Studio Code or IntelliJ IDEA

### Local Setup

#### Clone Repository
```bash
git clone https://github.com/piyush5046/placement-management.git
cd placement-management
```

#### Setup Frontend
```bash
cd frontend

# Install dependencies
npm install

# Start development server
ng serve

# Access at http://localhost:4200
```

#### Setup Backend
```bash
cd backend/placement-management-backend

# Install dependencies
mvn clean install

# Run application
mvn spring-boot:run

# Access at http://localhost:8080
```

#### Setup Database
```bash
# Create database
mysql -u root -p
CREATE DATABASE placement_management;
USE placement_management;

# Schema will be created by Hibernate on first run
# Or run migrations if using Flyway
```

#### Environment Setup
```bash
# Create .env file
cp .env.example .env

# Update with your local settings
# Database credentials, JWT secret, etc.
```

### Verify Setup

```bash
# Test backend connectivity
curl http://localhost:8080/api/health

# Test frontend build
ng build

# Run tests
ng test
mvn test
```

---

## Coding Standards

### TypeScript/Angular Guidelines

#### Naming Conventions
```typescript
// Classes and Interfaces - PascalCase
export class UserService { }
export interface UserModel { }

// Properties and Methods - camelCase
private userId: number;
public getUserProfile() { }

// Constants - UPPER_SNAKE_CASE
const MAX_USERS = 100;
const API_ENDPOINT = '/api/users';

// Files - kebab-case
// user-profile.component.ts
// user.service.ts
```

#### Code Style
```typescript
// Use strong typing
const users: User[] = [];
public getData(): Observable<User> { }

// Use dependency injection
constructor(private userService: UserService) { }

// Use readonly for immutability
readonly MAX_RETRIES = 3;

// Use arrow functions for callbacks
users.map(u => u.name);

// Avoid any type
let data: any; // ❌ Bad
let data: UserDTO; // ✅ Good
```

#### Component Structure
```typescript
@Component({
  selector: 'app-user-profile',
  templateUrl: './user-profile.component.html',
  styleUrls: ['./user-profile.component.css']
})
export class UserProfileComponent implements OnInit, OnDestroy {
  // Properties
  private destroy$ = new Subject<void>();
  public user: User;
  public isLoading = false;

  // Constructor
  constructor(private userService: UserService) { }

  // Lifecycle Hooks
  ngOnInit(): void {
    this.loadUser();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  // Public Methods
  public updateProfile(): void {
    // Implementation
  }

  // Private Methods
  private loadUser(): void {
    // Implementation
  }
}
```

### Java/Spring Boot Guidelines

#### Naming Conventions
```java
// Classes - PascalCase
public class UserService { }
public interface UserRepository { }

// Methods and Fields - camelCase
private String firstName;
public void getUserById(Long id) { }

// Constants - UPPER_SNAKE_CASE
public static final int MAX_PAGE_SIZE = 100;

// Packages - lowercase
com.example.placement.service
```

#### Code Style
```java
// Use @Autowired with constructor injection (preferred)
@Service
public class UserService {
  private final UserRepository repository;

  public UserService(UserRepository repository) {
    this.repository = repository;
  }
}

// Use @Transactional for database operations
@Transactional
public void updateUser(User user) {
  repository.save(user);
}

// Use custom exceptions
if (!user.isActive()) {
  throw new ResourceNotFoundException("User not found");
}

// Use consistent response format
public ResponseEntity<?> getUser(Long id) {
  User user = userService.getUserById(id);
  return ResponseEntity.ok(new ApiResponse<>(true, "Success", user));
}
```

### General Guidelines

1. **Keep it simple** - Write clean, readable code
2. **DRY principle** - Don't repeat yourself
3. **SOLID principles** - Follow SOLID design patterns
4. **Comments** - Only comment non-obvious logic
5. **Error handling** - Handle exceptions gracefully
6. **Performance** - Consider performance implications
7. **Security** - Always think about security

---

## Git Workflow

### Feature Branch Workflow

```bash
# 1. Create feature branch
git checkout -b feature/add-user-authentication

# 2. Make changes (commit frequently)
git add .
git commit -m "feat: add login component"

# 3. Push to GitHub
git push origin feature/add-user-authentication

# 4. Create Pull Request
# (Click "Compare & pull request" on GitHub)
```

### Branch Naming Conventions

```
feature/add-new-feature      # New feature
bugfix/fix-login-bug         # Bug fix
chore/update-dependencies    # Chores
docs/update-readme           # Documentation
refactor/improve-code        # Refactoring
test/add-unit-tests          # Tests
perf/optimize-query          # Performance
```

### Commit Workflow

1. Keep commits small and focused
2. Write clear commit messages
3. One change per commit when possible
4. Test before committing

```bash
# Good workflow
git add src/components/login.ts
git commit -m "feat: add login component"

git add src/services/auth.service.ts
git commit -m "feat: add authentication service"

git add src/guards/auth.guard.ts
git commit -m "feat: add auth route guard"
```

---

## Testing

### Frontend Testing

#### Unit Tests
```typescript
describe('UserService', () => {
  let service: UserService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [UserService],
      imports: [HttpClientTestingModule]
    });
    service = TestBed.inject(UserService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  it('should fetch user by id', () => {
    const mockUser = { id: 1, name: 'John' };
    
    service.getUserById(1).subscribe(user => {
      expect(user).toEqual(mockUser);
    });

    const req = httpMock.expectOne('/api/users/1');
    expect(req.request.method).toBe('GET');
    req.flush(mockUser);
  });

  afterEach(() => {
    httpMock.verify();
  });
});
```

#### Component Tests
```typescript
describe('UserProfileComponent', () => {
  let component: UserProfileComponent;
  let fixture: ComponentFixture<UserProfileComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [UserProfileComponent],
      providers: [UserService]
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(UserProfileComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should display user profile', () => {
    component.user = { id: 1, name: 'John' };
    fixture.detectChanges();

    const element = fixture.debugElement.query(By.css('.user-name'));
    expect(element.nativeElement.textContent).toContain('John');
  });
});
```

### Backend Testing

#### Unit Tests
```java
@SpringBootTest
public class UserServiceTest {
  
  @MockBean
  private UserRepository userRepository;
  
  @Autowired
  private UserService userService;
  
  @Test
  public void testGetUserById() {
    User user = new User();
    user.setId(1L);
    user.setName("John");
    
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    
    User result = userService.getUserById(1L);
    
    assertNotNull(result);
    assertEquals("John", result.getName());
  }
}
```

#### Integration Tests
```java
@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerTest {
  
  @Autowired
  private MockMvc mockMvc;
  
  @Test
  public void testGetUserEndpoint() throws Exception {
    mockMvc.perform(get("/api/users/1"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.name").value("John"));
  }
}
```

### Run Tests

```bash
# Frontend
ng test                    # Run unit tests
ng e2e                     # Run e2e tests

# Backend
mvn test                   # Run all tests
mvn test -Dtest=UserServiceTest  # Run specific test
```

---

## Pull Request Process

### Before Creating PR

1. **Update your branch**
   ```bash
   git fetch origin
   git rebase origin/main
   ```

2. **Run tests locally**
   ```bash
   ng test
   mvn test
   ```

3. **Build the project**
   ```bash
   ng build
   mvn clean package
   ```

4. **Check code quality**
   ```bash
   ng lint
   ```

### Create PR on GitHub

1. Go to repository on GitHub
2. Click "Compare & pull request"
3. Fill in PR title and description
4. Reference related issues with #123
5. Add appropriate labels
6. Request reviewers

### PR Template

```markdown
## Description
Brief description of changes

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update

## Testing
- [ ] Unit tests added/updated
- [ ] Integration tests added/updated
- [ ] Manual testing performed

## Checklist
- [ ] Code follows style guidelines
- [ ] Comments added for complex logic
- [ ] Documentation updated
- [ ] No new warnings generated
- [ ] Tests pass locally

## Related Issues
Closes #123
Related to #124
```

### PR Review Expectations

- Respond to comments constructively
- Request changes only if necessary
- Approve once requirements are met
- All feedback must be addressed
- Tests must pass

---

## Code Review

### Review Checklist

- [ ] Code follows style guidelines
- [ ] Logic is clear and correct
- [ ] No security vulnerabilities
- [ ] Performance is acceptable
- [ ] Tests cover the changes
- [ ] Documentation is updated
- [ ] No unnecessary dependencies added
- [ ] Commit messages are clear

### Review Comments

**Good Review Comments:**
```
Great work! Minor suggestion: we could simplify this loop 
using Array.map() for better readability.

Instead of:
for (let i = 0; i < users.length; i++) {
  results.push(users[i].name);
}

Consider:
results = users.map(u => u.name);
```

**Avoid:**
```
This is wrong.
```

---

## Commit Messages

### Format

```
<type>: <subject>

<body>

<footer>
```

### Types

- `feat`: A new feature
- `fix`: A bug fix
- `docs`: Documentation changes
- `style`: Code style changes
- `refactor`: Code refactoring
- `perf`: Performance improvements
- `test`: Adding/updating tests
- `chore`: Build/tool changes

### Examples

```
feat: add user authentication

- Implement JWT-based authentication
- Add login/register endpoints
- Add auth guards to protected routes
- Update user model with password field

Closes #123
```

```
fix: resolve profile loading bug

The user profile wasn't loading due to incorrect
API endpoint. Updated service to use correct URL.

Fixes #456
```

```
docs: update API documentation

Add detailed API endpoint documentation
including request/response examples.
```

---

## Documentation

### Update These Files

When making changes, update relevant documentation:

1. **README.md** - Project overview
2. **ARCHITECTURE.md** - Architecture changes
3. **API documentation** - New endpoints
4. **Code comments** - Complex logic
5. **CHANGELOG.md** - Version changes

### Documentation Style

```markdown
# Clear Headings

Use clear, descriptive headings.

## Subheadings

Organize information hierarchically.

### Code Examples

Show examples for complex concepts:

\`\`\`typescript
// Example code
const user = { name: 'John' };
\`\`\`

### Lists

- Use bullets for unordered lists
- Keep items concise

1. Use numbers for ordered lists
2. Explain step-by-step processes

### Links

[Link text](url) for relevant references.
```

### Update API Documentation

```markdown
### GET /api/users/:id

Retrieve user profile by ID.

**Parameters:**
- `id` (path): User ID

**Response:**
\`\`\`json
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com"
}
\`\`\`

**Status Codes:**
- 200: Success
- 404: User not found
- 401: Unauthorized
```

---

## Troubleshooting

### Common Issues

#### Build Fails Locally
```bash
# Frontend
rm -rf node_modules package-lock.json
npm install
ng build

# Backend
mvn clean install
mvn compile
```

#### Tests Failing
```bash
# Ensure dependencies are updated
npm update
mvn update-snapshots

# Run specific test with verbose output
ng test --browsers=Chrome --watch=true
mvn test -X
```

#### Git Conflicts
```bash
# Update your branch with main
git fetch origin
git rebase origin/main

# Resolve conflicts, then continue
git add .
git rebase --continue
```

---

## Resources

- **GitHub Issues**: Report bugs and request features
- **Discussions**: General questions and discussions
- **Documentation**: README, Architecture, API docs
- **Code Examples**: Reference existing implementations

---

## Getting Help

- Check existing issues and documentation
- Ask in GitHub discussions
- Comment on related issues
- Contact maintainers

---

Thank you for contributing to Placement Management System! 🎉

**Last Updated**: January 1, 2024
**Version**: 1.0
