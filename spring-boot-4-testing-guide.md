# Comprehensive Guide to Spring Boot 4 Testing

## Table of Contents
1. [Introduction](#introduction)
2. [Project Structure](#project-structure)
3. [Testing Dependencies](#testing-dependencies)
4. [Unit Testing](#unit-testing)
5. [Integration Testing](#integration-testing)
6. [Testing REST Controllers](#testing-rest-controllers)
7. [Testing with MockMvc](#testing-with-mockmvc)
8. [Testing with Testcontainers](#testing-with-testcontainers)
9. [Best Practices](#best-practices)
10. [Conclusion](#conclusion)

## Introduction

Spring Boot 4 brings several improvements to the testing ecosystem, making it easier than ever to write comprehensive tests for your applications. This guide will walk you through different testing strategies using a real-world Spring Boot 4 application with OpenTelemetry integration.

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/example/otel/
│   │       ├── config/          # Configuration classes
│   │       ├── controller/      # REST controllers
│   │       ├── entity/          # JPA entities
│   │       ├── repository/      # Data repositories
│   │       ├── service/         # Business logic
│   │       └── OtelApplication.java
│   └── resources/
│       ├── application.yaml     # Application properties
│       └── logback-spring.xml   # Logging configuration
└── test/
    └── java/
        └── com/example/otel/
            ├── controller/      # Controller tests
            ├── service/         # Service tests
            └── OtelApplicationTests.java
```

## Testing Dependencies

Spring Boot Starters provide all necessary testing dependencies. Here are the key ones:

- `spring-boot-starter-test` - Core testing starter
- `junit-jupiter` - JUnit 5 testing framework
- `mockito-core` - Mocking framework
- `testcontainers` - For integration testing with real services

## Unit Testing

### Service Layer Testing

```java
@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;
    
    @InjectMocks
    private ItemService itemService;
    
    @Test
    void shouldReturnAllItems() {
        // Given
        List<Item> expectedItems = List.of(
            new Item(1L, "Item 1"),
            new Item(2L, "Item 2")
        );
        when(itemRepository.findAll()).thenReturn(expectedItems);
        
        // When
        List<Item> actualItems = itemService.getAllItems();
        
        // Then
        assertThat(actualItems).hasSize(2);
        assertThat(actualItems.get(0).getName()).isEqualTo("Item 1");
        verify(itemRepository, times(1)).findAll();
    }
}
```

## Integration Testing

### Repository Testing with @DataJpaTest

```java
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ItemRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;
    
    @Autowired
    private ItemRepository itemRepository;
    
    @Test
    void whenFindById_thenReturnItem() {
        // Given
        Item item = new Item("Test Item");
        entityManager.persist(item);
        entityManager.flush();
        
        // When
        Optional<Item> found = itemRepository.findById(item.getId());
        
        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo(item.getName());
    }
}
```

## Testing REST Controllers

### Using @WebMvcTest

```java
@WebMvcTest(ItemController.class)
class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private ItemService itemService;
    
    @Test
    void shouldReturnAllItems() throws Exception {
        // Given
        List<Item> items = List.of(
            new Item(1L, "Item 1"),
            new Item(2L, "Item 2")
        );
        when(itemService.getAllItems()).thenReturn(items);
        
        // When & Then
        mockMvc.perform(get("/api/items")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("Item 1")));
    }
}
```

## Testing with Testcontainers

For integration tests with real databases:

```java
@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class ItemControllerIntegrationTest {

    @Container
    private static final PostgreSQLContainer<?> postgres = 
        new PostgreSQLContainer<>("postgres:15-alpine");
    
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void shouldCreateItem() throws Exception {
        String itemJson = "{\"name\":\"New Item\"}";
        
        mockMvc.perform(post("/api/items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(itemJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New Item"));
    }
}
```

## Best Practices

1. **Isolate Tests**: Keep unit tests fast and independent
2. **Use Test Slices**: Leverage `@WebMvcTest`, `@DataJpaTest` for focused testing
3. **Test Behavior, Not Implementation**: Focus on what the code does, not how it does it
4. **Use Testcontainers**: For integration testing with real services
5. **Keep Tests Maintainable**: Follow the Arrange-Act-Assert pattern
6. **Use AssertJ**: For more readable assertions
7. **Test Edge Cases**: Don't just test the happy path

## Conclusion

Spring Boot 4 provides a robust testing framework that makes it easy to write comprehensive tests for your application. By combining unit tests, integration tests, and end-to-end tests, you can ensure your application works as expected in all scenarios.

Remember to:
- Write tests for critical business logic
- Use appropriate test scopes
- Keep tests maintainable and readable
- Run tests as part of your CI/CD pipeline

Happy testing! 🚀

## Additional Resources

- [Spring Boot Testing Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.testing)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Testcontainers](https://www.testcontainers.org/)
- [AssertJ Documentation](https://assertj.github.io/doc/)
