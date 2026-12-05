package stackover.resource.service.rest.out;

import jakarta.persistence.EntityManager;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;
import stackover.resource.service.SpringSimpleContextTest;
import stackover.resource.service.dto.request.ProfileUserDto;
import stackover.resource.service.entity.question.Tag;
import stackover.resource.service.entity.user.User;
import stackover.resource.service.feign.AuthServiceClient;
import stackover.resource.service.feign.ProfileServiceClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
class ResourceQuestionControllerTest extends SpringSimpleContextTest {

    @Autowired
    private EntityManager entityManager;

    @MockBean
    private AuthServiceClient authServiceClient;

    @MockBean
    private ProfileServiceClient profileServiceClient;

    private void prepareUser() {
        User user = new User();
        user.setAccountId(100L);
        user.setFullName("Test User");
        user.setImageLink("https://example.com/image.jpg");

        entityManager.persist(user);
        entityManager.flush();

        when(authServiceClient.isAccountExist(100L)).thenReturn(true);

        when(profileServiceClient.getUserProfile(100L))
                .thenReturn(new ProfileUserDto(
                        null, 100L, "test@example.com", "Test Full Name", "Moscow",
                        null, null, null, null, null, null, null, null, true));
    }

    private void prepareTag(String name, String description) {
        Tag tag = new Tag();
        tag.setName(name);
        tag.setDescription(description);
        entityManager.persist(tag);
        entityManager.flush();
    }

    @Test
    void addNewQuestionSuccessTest() throws Exception {
        prepareUser();
        prepareTag("java", "Java programming");

        String request = """
                {
                    "title": "How to use Java?",
                    "description": "Java question description",
                    "tags": [
                        {
                            "id": null,
                            "name": "java",
                            "description": "Java programming"
                        }
                    ]
                }
                """;

        mockMvc.perform(post("/api/user/question")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("How to use Java?"))
                .andExpect(jsonPath("$.authorId").value(100))
                .andExpect(jsonPath("$.authorName").value("Test User"))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.description").value("Java question description"))
                .andExpect(jsonPath("$.listTagDto[0].name").value("java"));

        Long questionCount = entityManager.createQuery(
                "select count(q) from Question q where q.title = :title",
                Long.class
        ).setParameter("title", "How to use Java?").getSingleResult();

        assertEquals(1L, questionCount);
    }

    @Test
    void addNewQuestionWithMultipleTagsTest() throws Exception {
        prepareUser();
        prepareTag("java", "Java programming");
        prepareTag("spring", "Spring framework");

        String request = """
                {
                    "title": "Question with multiple tags",
                    "description": "Description of the question",
                    "tags": [
                        {"id": null, "name": "java", "description": "Java programming"},
                        {"id": null, "name": "spring", "description": "Spring framework"}
                    ]
                }
                """;

        mockMvc.perform(post("/api/user/question")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Question with multiple tags"))
                .andExpect(jsonPath("$.listTagDto.length()").value(2));

        Long questionCount = entityManager.createQuery(
                "select count(q) from Question q where q.title = :title",
                Long.class
        ).setParameter("title", "Question with multiple tags").getSingleResult();

        assertEquals(1L, questionCount);
    }

    @Test
    void addNewQuestionWithBlankTitleTest() throws Exception {
        String request = """
                {
                    "title": "",
                    "description": "Java question description",
                    "tags": [{"id": 1, "name": "java", "description": "Java"}]
                }
                """;

        mockMvc.perform(post("/api/user/question")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authServiceClient, profileServiceClient);
    }

    @Test
    void addNewQuestionWithBlankDescriptionTest() throws Exception {
        String request = """
                {
                    "title": "How to use Java?",
                    "description": "",
                    "tags": [{"id": 1, "name": "java", "description": "Java"}]
                }
                """;

        mockMvc.perform(post("/api/user/question")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authServiceClient, profileServiceClient);
    }

    @Test
    void addNewQuestionWithEmptyTagsTest() throws Exception {
        String request = """
                {
                    "title": "How to use Java?",
                    "description": "Java question description",
                    "tags": []
                }
                """;

        mockMvc.perform(post("/api/user/question")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authServiceClient, profileServiceClient);
    }

    @Test
    void addNewQuestionWithoutTitleTest() throws Exception {
        String request = """
                {
                    "description": "Java question description",
                    "tags": [{"id": 1, "name": "java", "description": "Java"}]
                }
                """;

        mockMvc.perform(post("/api/user/question")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authServiceClient, profileServiceClient);
    }

    @Test
    void addNewQuestionWithoutDescriptionTest() throws Exception {
        String request = """
                {
                    "title": "How to use Java?",
                    "tags": [{"id": 1, "name": "java", "description": "Java"}]
                }
                """;

        mockMvc.perform(post("/api/user/question")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authServiceClient, profileServiceClient);
    }

    @Test
    void addNewQuestionWithoutTagsTest() throws Exception {
        String request = """
                {
                    "title": "How to use Java?",
                    "description": "Java question description"
                }
                """;

        mockMvc.perform(post("/api/user/question")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authServiceClient, profileServiceClient);
    }

    @Test
    @Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD,
            value = "/scripts/out/ResourceQuestionControllerTest/getQuestionById/BeforeTest.sql")
    @Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD,
            value = "/scripts/out/ResourceQuestionControllerTest/getQuestionById/AfterTest.sql")
    void getQuestionByIdSuccessTest() throws Exception {
        when(profileServiceClient.getUserProfile(100L))
                .thenReturn(new ProfileUserDto(
                        null, 100L, "test@example.com", "Test Full Name", "Moscow",
                        null, null, null, null, null, null, null, null, true));
        mockMvc.perform(MockMvcRequestBuilders.get("/api/user/question/100?accountId=100"))
                .andDo(print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").value(100))
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Test Question"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.authorId").value(100))
                .andExpect(MockMvcResultMatchers.jsonPath("$.authorName").value("Test Full Name"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.email").value("test@example.com"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.description").value("Content of test question"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.viewCount").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.authorReputation").value(50))
                .andExpect(MockMvcResultMatchers.jsonPath("$.countAnswer").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.countValuable").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.countVote").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.voteTypeQuestion").value("UP"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.listTagDto[0].name").value("java"));
    }
    @Test
    @Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD,
            value = "/scripts/out/ResourceQuestionControllerTest/getQuestionById/BeforeTest.sql")
    @Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD,
            value = "/scripts/out/ResourceQuestionControllerTest/getQuestionById/AfterTest.sql")
    void getQuestionByIdWithoutVoteTest() throws Exception {
        // Запрашивает аккаунт 101, который не голосовал: voteTypeQuestion пуст.
        when(profileServiceClient.getUserProfile(100L))
                .thenReturn(new ProfileUserDto(
                        null, 100L, "test@example.com", "Test Full Name", "Moscow",
                        null, null, null, null, null, null, null, null, true));
        mockMvc.perform(MockMvcRequestBuilders.get("/api/user/question/100?accountId=101"))
                .andDo(print())
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.countVote").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$.voteTypeQuestion").isEmpty());
    }
    @Test
    @Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD,
            value = "/scripts/out/ResourceQuestionControllerTest/getQuestionById/BeforeTest.sql")
    @Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD,
            value = "/scripts/out/ResourceQuestionControllerTest/getQuestionById/AfterTest.sql")
    void getQuestionByIdQuestionNotFoundTest() {
        ServletException exception = assertThrows(ServletException.class,
                () -> mockMvc.perform(MockMvcRequestBuilders.get("/api/user/question/999?accountId=100")));
        assertInstanceOf(IllegalArgumentException.class, exception.getCause());
        assertEquals("Question not found: 999", exception.getCause().getMessage());
    }
    @Test
    @Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD,
            value = "/scripts/out/ResourceQuestionControllerTest/getQuestionById/BeforeTest.sql")
    @Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD,
            value = "/scripts/out/ResourceQuestionControllerTest/getQuestionById/AfterTest.sql")
    void getQuestionByIdNotPositiveIdTest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/user/question/0?accountId=100"))
                .andDo(print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }
    @Test
    @Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD,
            value = "/scripts/out/ResourceQuestionControllerTest/getQuestionById/BeforeTest.sql")
    @Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD,
            value = "/scripts/out/ResourceQuestionControllerTest/getQuestionById/AfterTest.sql")
    void getQuestionByIdWithoutAccountIdTest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/user/question/100"))
                .andDo(print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }
}